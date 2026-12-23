package edu.uqu.seaguard.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public final class MonitoringDto {
    private MonitoringDto(){}
    public record Coordinates(@NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,@NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude){}
    public record Gps(Long tripId,String status,Double latitude,Double longitude,LocalDateTime lastUpdate){}
    public record AlertView(Long alertId, Long tripId, String boat, String type, String status,
                            LocalDateTime triggeredAt, Double latitude, Double longitude, String notes,
                            LocalDateTime expectedReturnTime){}
    public record Resolution(@Size(max=1000) String notes){}
}
