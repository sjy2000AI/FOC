package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.Getter;

@Data
@TableName("maycur_flight_order_detail")
public class MaycurFlightOrderDetail {
    private static final long serialVersionUID = 1L;

    @Getter
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Getter
    private String toId;

    private String ticketNo;

    private String ticketNoAc;

    private String originalTicketNo;

    private String sequence;

    private String flightNo;

    private String isInternationalFlight;

    private String airlineName;

    private String airlineCode;

    private String aircraftType;

    private String passengerSourceId;

    private String passengerEmployeeId;

    private String passengerName;

    private String applyChangeAt;

    private String changedAt;

    private String refundAt;

    private String departureAt;

    private String departureTimeZone;

    private String departurePortCode;

    private String departurePortName;

    private String departureCityCode;

    private String departureCityCodePfc;

    private String departureCityName;

    private String arrivalAt;

    private String arrivalTimeZone;

    private String arrivalPortCode;

    private String arrivalPortName;

    private String arrivalCityCode;

    private String arrivalCityCodePfc;

    private String arrivalCityName;

    private int flyDuration;

    private String cabin;

    private String airlineCabinName;

    private String subCabin;

    private Double ticketFee;

    private Double taxableTicketFee;

    private Double standardTicketFee;

    private Double discount;

    private Double taxFee;

    private Double oilFee;

    private String currency;

    private String printNo;

    private String printTicketNo;

    private String printAmount;

    private String lowFlightNo;

    private String lowCabin;

    private String lowAmount;

    private Double lowDiscount;

    private Double totalPayFee;


    public void setToId(String toId) {
        this.toId = toId;
    }
}
