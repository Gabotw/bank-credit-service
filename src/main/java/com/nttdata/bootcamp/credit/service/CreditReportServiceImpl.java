package com.nttdata.bootcamp.credit.service;

import com.nttdata.bootcamp.credit.dto.CreditProductReport;
import com.nttdata.bootcamp.credit.exception.BusinessRuleException;
import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditMovement;
import com.nttdata.bootcamp.credit.model.CreditMovementType;
import com.nttdata.bootcamp.credit.model.CreditType;
import com.nttdata.bootcamp.credit.repository.CreditMovementRepository;
import com.nttdata.bootcamp.credit.repository.CreditRepository;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Genera reportes combinando créditos y movimientos con la API de Streams. */
@Service
@RequiredArgsConstructor
public class CreditReportServiceImpl implements CreditReportService {

  private final CreditRepository creditRepository;
  private final CreditMovementRepository movementRepository;

  @Override
  public Flowable<CreditProductReport> productReport(LocalDate from, LocalDate to) {
    if (from.isAfter(to)) {
      return Flowable.error(new BusinessRuleException("La fecha inicial es posterior a la final"));
    }
    LocalDateTime start = from.atStartOfDay().minusNanos(1);
    LocalDateTime end = to.plusDays(1).atStartOfDay();
    return Single.zip(
            creditRepository.findAll().toList(),
            movementRepository.findByCreatedAtBetween(start, end).toList(),
            (credits, movements) -> build(credits, movements, start, end))
        .flattenAsFlowable(reports -> reports);
  }

  private List<CreditProductReport> build(
      List<Credit> credits, List<CreditMovement> movements, LocalDateTime start,
      LocalDateTime end) {
    Map<String, CreditType> typeByCredit =
        credits.stream().collect(Collectors.toMap(Credit::getId, Credit::getType));
    Map<CreditType, List<CreditMovement>> movementsByType =
        movements.stream()
            .filter(m -> typeByCredit.containsKey(m.getCreditId()))
            .collect(Collectors.groupingBy(m -> typeByCredit.get(m.getCreditId())));
    Map<CreditType, Long> grantedByType =
        credits.stream()
            .filter(c -> c.getCreatedAt().isAfter(start) && c.getCreatedAt().isBefore(end))
            .collect(Collectors.groupingBy(Credit::getType, Collectors.counting()));
    return Arrays.stream(CreditType.values())
        .map(
            type -> {
              List<CreditMovement> list = movementsByType.getOrDefault(type, List.of());
              return new CreditProductReport(
                  type,
                  grantedByType.getOrDefault(type, 0L),
                  list.size(),
                  sum(list, CreditMovementType.DISBURSEMENT),
                  sum(list, CreditMovementType.CHARGE),
                  sum(list, CreditMovementType.PAYMENT));
            })
        .toList();
  }

  private BigDecimal sum(List<CreditMovement> movements, CreditMovementType type) {
    return movements.stream()
        .filter(m -> m.getType() == type)
        .map(CreditMovement::getAmount)
        .filter(Objects::nonNull)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }
}
