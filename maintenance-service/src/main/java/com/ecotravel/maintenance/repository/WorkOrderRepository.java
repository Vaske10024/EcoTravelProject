package com.ecotravel.maintenance.repository;

import com.ecotravel.maintenance.dto.response.UnitMaintenanceSummaryResponse;
import com.ecotravel.maintenance.dto.response.WorkerLoadSummaryResponse;
import com.ecotravel.maintenance.entity.WorkOrder;
import com.ecotravel.maintenance.entity.WorkOrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    @Override
    @EntityGraph(attributePaths = {"worker", "task"})
    Optional<WorkOrder> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"worker", "task"})
    List<WorkOrder> findAll();

    @Query("""
            select count(wo)
            from WorkOrder wo
            where wo.worker.id = :workerId
              and wo.scheduledFor >= :windowStart
              and wo.scheduledFor < :windowEnd
              and wo.status in :statuses
            """)
    long countActiveAssignmentsForWorker(@Param("workerId") Long workerId,
                                         @Param("windowStart") LocalDateTime windowStart,
                                         @Param("windowEnd") LocalDateTime windowEnd,
                                         @Param("statuses") Collection<WorkOrderStatus> statuses);

    @Query("""
            select count(wo)
            from WorkOrder wo
            where wo.unitId = :unitId
              and wo.task.id = :taskId
              and wo.scheduledFor >= :windowStart
              and wo.scheduledFor < :windowEnd
              and wo.status in :statuses
            """)
    long countOpenOrdersForUnitAndTask(@Param("unitId") Long unitId,
                                       @Param("taskId") Long taskId,
                                       @Param("windowStart") LocalDateTime windowStart,
                                       @Param("windowEnd") LocalDateTime windowEnd,
                                       @Param("statuses") Collection<WorkOrderStatus> statuses);

    @Query("""
            select new com.ecotravel.maintenance.dto.response.WorkerLoadSummaryResponse(
                w.id,
                concat(w.firstName, ' ', w.lastName),
                w.speciality,
                count(wo.id),
                coalesce(sum(case when wo.status = com.ecotravel.maintenance.entity.WorkOrderStatus.PENDING then 1 else 0 end), 0),
                coalesce(sum(case when wo.status = com.ecotravel.maintenance.entity.WorkOrderStatus.IN_PROGRESS then 1 else 0 end), 0),
                coalesce(avg(t.estimatedDurationHours), 0.0)
            )
            from Worker w
            left join WorkOrder wo on wo.worker = w
            left join wo.task t
            group by w.id, w.firstName, w.lastName, w.speciality
            order by count(wo.id) desc
            """)
    List<WorkerLoadSummaryResponse> findWorkerLoadSummary();

    @Query("""
            select new com.ecotravel.maintenance.dto.response.UnitMaintenanceSummaryResponse(
                wo.unitId,
                count(wo.id),
                coalesce(sum(case when wo.status = com.ecotravel.maintenance.entity.WorkOrderStatus.COMPLETED then 1 else 0 end), 0),
                coalesce(sum(case when wo.status <> com.ecotravel.maintenance.entity.WorkOrderStatus.COMPLETED then 1 else 0 end), 0),
                coalesce(sum(t.estimatedDurationHours), 0),
                max(wo.scheduledFor)
            )
            from WorkOrder wo
            join wo.task t
            group by wo.unitId
            order by count(wo.id) desc
            """)
    List<UnitMaintenanceSummaryResponse> findUnitMaintenanceSummary();

    @Query("""
        select count(wo)
        from WorkOrder wo
        where wo.worker.id = :workerId
          and wo.scheduledFor >= :windowStart
          and wo.scheduledFor < :windowEnd
          and wo.status in :statuses
          and (:excludeWorkOrderId is null or wo.id <> :excludeWorkOrderId)
        """)
    long countActiveAssignmentsForWorker(
            @Param("workerId") Long workerId,
            @Param("windowStart") LocalDateTime windowStart,
            @Param("windowEnd") LocalDateTime windowEnd,
            @Param("statuses") Collection<WorkOrderStatus> statuses,
            @Param("excludeWorkOrderId") Long excludeWorkOrderId
    );

}
