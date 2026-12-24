package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ReportServiceImpl implements ReportService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while(!begin.isEqual(end)){
            begin=begin.plusDays(1);
            dateList.add(begin);
        }
        List<BigDecimal> turnoverList = new ArrayList<>();
        for (LocalDate date : dateList) {
            LocalDateTime min = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime max = LocalDateTime.of(date, LocalTime.MAX);
            Map map = new HashMap();
            map.put("min", min);
            map.put("max", max);
            map.put("status", Orders.COMPLETED);
            BigDecimal turnover = orderMapper.sumByMap(map);
            turnover = turnover == null ? BigDecimal.valueOf(0.0) : turnover;
            turnoverList.add(turnover);
        }
        String ListString1 = StringUtil.join(",", turnoverList);
        String ListString2 = StringUtil.join(",", dateList);
        return TurnoverReportVO
                .builder()
                .turnoverList(ListString1)
                .dateList(ListString2)
                .build();
    }

    @Override
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while(!begin.isEqual(end)){
            begin=begin.plusDays(1);
            dateList.add(begin);
        }
        List<Integer> userTotalList = new ArrayList<>();
        List<Integer> newUserAmountList = new ArrayList<>();
        for (LocalDate date : dateList) {
            LocalDateTime min = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime max = LocalDateTime.of(date, LocalTime.MAX);
            Map mapNew = new HashMap();
            mapNew.put("min", min);
            mapNew.put("max", max);
            Integer userTotal = userMapper.countByMap(mapNew);
            userTotalList.add(userTotal);
            Map mapTotal = new HashMap();
            mapTotal.put("max", max);
            Integer newUserAmount = userMapper.countByMap(mapTotal);
            newUserAmountList.add(newUserAmount);
        }
        String ListString1 = StringUtil.join(",", dateList);
        String ListString2 = StringUtil.join(",", userTotalList);
        String ListString3 = StringUtil.join(",", newUserAmountList);

        return UserReportVO.builder()
                .dateList(ListString1)
                .totalUserList(ListString2)
                .newUserList(ListString3)
                .build();
    }

    @Override
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while(!begin.isEqual(end)){
            begin=begin.plusDays(1);
            dateList.add(begin);
        }
        List<Integer> orderCountList = new ArrayList<>();
        List<Integer> validOrderList = new ArrayList<>();
        Integer orderCountTotal=0;
        Integer validOrderCountTotal=0;
        for (LocalDate date : dateList) {
            LocalDateTime min = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime max = LocalDateTime.of(date, LocalTime.MAX);
            Map map = new HashMap();
            map.put("min", min);
            map.put("max", max);
            Integer orderCount = orderMapper.countByMap(map);
            orderCountList.add(orderCount);
            Integer validOrderCount = orderMapper.countCompletedByMap(map);
            validOrderList.add(validOrderCount);
            orderCountTotal+=orderCount;
            validOrderCountTotal+=validOrderCount;
        }
        double orderCompletionRate = 0.0;
        if (orderCountTotal > 0) {
            orderCompletionRate = validOrderCountTotal.doubleValue() / orderCountTotal;
        }

        return OrderReportVO
                .builder()
                .dateList(StringUtil.join(",",dateList))
                .validOrderCountList(StringUtil.join(",",validOrderList))
                .orderCountList(StringUtil.join(",",orderCountList))
                .orderCompletionRate(orderCompletionRate)
                .totalOrderCount(orderCountTotal)
                .validOrderCount(validOrderCountTotal)
                .build();
    }

    @Override
    public SalesTop10ReportVO getTop10Static(LocalDate begin, LocalDate end) {
        List<String> nameList = new ArrayList<>();
        List<Integer> numberList = new ArrayList<>();
        LocalDateTime min = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime max = LocalDateTime.of(end, LocalTime.MAX);
        Map map = new HashMap();
        map.put("min", min);
        map.put("max", max);
        map.put("status", Orders.COMPLETED);
        List<GoodsSalesDTO> list = orderDetailMapper.getTop10ByMap(map);
        for (GoodsSalesDTO dto : list) {
            nameList.add(dto.getName());
            numberList.add(dto.getNumber());
        }
        String nameList1 = StringUtil.join(",", nameList);
        String numberList1 = StringUtil.join(",", numberList);


        return SalesTop10ReportVO
                .builder()
                .nameList(nameList1)
                .numberList(numberList1)
                .build();
    }


}
