package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.util.stream.Collectors;

import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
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
    @Autowired
    private WorkspaceService workspaceService;


    private String join(List<?> list){
        return list.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while(begin.isBefore(end)){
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
        String ListString1 = join(turnoverList);
        String ListString2 = join(dateList);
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
        while(begin.isBefore(end)){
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
            newUserAmountList.add(userMapper.countByMap(mapNew));
            Map mapTotal = new HashMap();
            mapTotal.put("max", max);
            userTotalList.add(userMapper.countByMap(mapTotal));
        }
        String ListString1 = join(dateList);
        String ListString2 = join(userTotalList);
        String ListString3 = join(newUserAmountList);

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
        while(begin.isBefore(end)){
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
            map.put("status", Orders.COMPLETED);
            Integer validOrderCount = orderMapper.countByMap(map);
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
                .dateList(join(dateList))
                .validOrderCountList(join(validOrderList))
                .orderCountList(join(orderCountList))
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
        String nameList1 = join(nameList);
        String numberList1 = join(numberList);


        return SalesTop10ReportVO
                .builder()
                .nameList(nameList1)
                .numberList(numberList1)
                .build();
    }

    @Override
    public void getBussinessData(HttpServletResponse response) throws IOException {
        LocalDateTime begin = LocalDateTime.of(LocalDate.now().minusDays(30), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX);
        BusinessDataVO businessData = workspaceService.getBusinessData(begin, end);
        InputStream inPutStream = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");
        XSSFWorkbook sheets = new XSSFWorkbook(inPutStream);
        XSSFSheet sheet1 = sheets.getSheet("Sheet1");
        sheet1.getRow(1).getCell(1).setCellValue("时间从"+begin+"-"+end);
        XSSFRow row = sheet1.getRow( 3);
        row.getCell(2).setCellValue(businessData.getTurnover());
        row.getCell(4).setCellValue(businessData.getOrderCompletionRate());
        row.getCell(6).setCellValue(businessData.getNewUsers());

        row = sheet1.getRow(4);
        row.getCell( 2).setCellValue(businessData.getValidOrderCount());
        row.getCell(4).setCellValue(businessData.getUnitPrice());

        for (int i = 0; i < 30; i++) {
            begin = begin.plusDays(i);
            end = end.plusDays(i).minusDays(29);
            businessData = workspaceService.getBusinessData(begin, end);
            row = sheet1.getRow(7 + i);
            row.getCell(1).setCellValue(LocalDate.now().minusDays(30).plusDays(i).toString());
            row.getCell(2).setCellValue(businessData.getTurnover());
            row.getCell(4).setCellValue(businessData.getOrderCompletionRate());
            row.getCell(6).setCellValue(businessData.getNewUsers());
            row.getCell(3).setCellValue(businessData.getValidOrderCount());
            row.getCell(5).setCellValue(businessData.getUnitPrice());

        }



        ServletOutputStream outputStream = response.getOutputStream();
        sheets.write(outputStream);
        outputStream.close();
        sheets.close();


    }


}
