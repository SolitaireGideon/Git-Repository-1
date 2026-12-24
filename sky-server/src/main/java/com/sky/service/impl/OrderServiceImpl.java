package com.sky.service.impl;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.util.stream.Collectors;
import java.util.Collections;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import com.alibaba.fastjson.JSON;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.OrderService;
import com.sky.vo.OrderSubmitVO;
import com.sky.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.Address;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private WebSocketServer webSocketServer;



    @Transactional(rollbackFor = Exception.class)
    @Override
    public OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO) {
        AddressBook addressBook = addressBookMapper.getById(ordersSubmitDTO.getAddressBookId());
        if (addressBook == null || !addressBook.getUserId().equals(BaseContext.getCurrentId())) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        Long userId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.lockCart(userId);
        if(shoppingCartList.size()==0){
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO,orders);
        int packs=0;
        java.math.BigDecimal subtotal=java.math.BigDecimal.ZERO;
        for(ShoppingCart item:shoppingCartList){
            packs+=item.getNumber();
            subtotal=subtotal.add(item.getAmount().multiply(java.math.BigDecimal.valueOf(item.getNumber())));
        }
        java.math.BigDecimal amount=subtotal.add(java.math.BigDecimal.valueOf(packs+6L));
        if(ordersSubmitDTO.getAmount()==null||amount.compareTo(ordersSubmitDTO.getAmount())!=0){
            throw new OrderBusinessException("购物袋金额已变化，请重新结算");
        }
        if(ordersSubmitDTO.getTablewareStatus()==null||ordersSubmitDTO.getTablewareNumber()==null
                ||ordersSubmitDTO.getTablewareNumber()<0||ordersSubmitDTO.getTablewareNumber()>20
                ||(ordersSubmitDTO.getTablewareStatus()!=0&&ordersSubmitDTO.getTablewareStatus()!=1)){
            throw new OrderBusinessException("请选择餐具数量");
        }
        orders.setAmount(amount);
        orders.setPackAmount(packs);
        orders.setPayMethod(0);
        if(Integer.valueOf(1).equals(orders.getDeliveryStatus())){
            orders.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(30));
        }else if(orders.getEstimatedDeliveryTime()==null||orders.getEstimatedDeliveryTime().isBefore(LocalDateTime.now().plusMinutes(25))){
            throw new OrderBusinessException("请重新选择配送时间");
        }
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setPhone(addressBook.getPhone());
        orders.setConsignee(addressBook.getConsignee());
        orders.setAddress(addressBook.getDetail());
        orders.setUserId(userId);
        orderMapper.insert(orders);
        List<OrderDetail>  orderDetailList = new ArrayList<>();
        for (ShoppingCart cart : shoppingCartList) {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cart,orderDetail);
            orderDetail.setOrderId(orders.getId());
            orderDetailList.add(orderDetail);
        }
        orderDetailMapper.insertBatch(orderDetailList);
        shoppingCartMapper.cleanShoppingCart(userId);
        OrderSubmitVO orderSubmitVO = OrderSubmitVO.builder()
                .id(orders.getId())
                .orderTime(orders.getOrderTime())
                .orderNumber(orders.getNumber())
                .orderAmount(orders.getAmount())
                .build();

        return orderSubmitVO;
    }

    @Override
    public void reminder(Long id) {
        Orders order = orderMapper.getById(id);
        if (order == null || !order.getUserId().equals(BaseContext.getCurrentId())) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        Map map = new HashMap();
        map.put("type",2);//1表示来单提醒2表示客户催单
        map.put("orderId",id);
        map.put("content","订单号:"+order.getNumber());
        String jsonString = JSON.toJSONString(map);
        webSocketServer.sendToAllClient(jsonString);
    }

    @Autowired
    private Environment environment;

    @Override
    public Map<String,Object> history(int offset){
        List<Orders> orders=orderMapper.history(BaseContext.getCurrentId(),Math.max(0,offset));
        Map<Long,List<Map<String,Object>>> lines=new HashMap<>();
        for(Orders order:orders){
            lines.put(order.getId(),new ArrayList<>());
        }
        if(!orders.isEmpty()){
            for(OrderDetail detail:orderDetailMapper.listByOrderIds(new ArrayList<>(lines.keySet()))){
                Map<String,Object> item=new HashMap<>();
                item.put("name",detail.getName());
                item.put("image",detail.getImage());
                item.put("flavor",detail.getDishFlavor());
                item.put("qty",detail.getNumber());
                item.put("price",detail.getAmount());
                lines.get(detail.getOrderId()).add(item);
            }
        }
        LocalDateTime now=LocalDateTime.now();
        List<Map<String,Object>> rows=new ArrayList<>();
        for(Orders order:orders){
            Map<String,Object> row=new HashMap<>();
            row.put("id",order.getId());
            row.put("number",order.getNumber());
            row.put("status",order.getStatus());
            row.put("simulated",Integer.valueOf(99).equals(order.getPayMethod()));
            row.put("amount",order.getAmount());
            row.put("pack",order.getPackAmount());
            row.put("time",order.getOrderTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            row.put("remaining",Math.max(0,Duration.between(now,order.getOrderTime().plusMinutes(15)).toMillis()));
            row.put("address",order.getAddress());
            row.put("consignee",order.getConsignee());
            row.put("phone",order.getPhone());
            row.put("remark",order.getRemark());
            row.put("cancel_reason",order.getCancelReason());
            row.put("tableware_status",Objects.toString(order.getTablewareStatus(),null));
            row.put("tableware_number",String.valueOf(order.getTablewareNumber()));
            row.put("delivery_status",Objects.toString(order.getDeliveryStatus(),null));
            row.put("estimated_delivery_time",order.getEstimatedDeliveryTime()==null?null:
                    order.getEstimatedDeliveryTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            row.put("lines",lines.get(order.getId()));
            rows.add(row);
        }
        Map<String,Object> data=new HashMap<>();
        data.put("orders",rows);
        data.put("demo",environment.acceptsProfiles(Profiles.of("dev")));
        return data;
    }

    @Override
    public void cancel(Long id){
        LocalDateTime now=LocalDateTime.now();
        if(orderMapper.cancelPending(id,BaseContext.getCurrentId(),now,now.minusMinutes(15))==0){
            throw new OrderBusinessException("订单已过期或状态已变化");
        }
    }

    @Override
    public void demoPayment(Long id){
        if(!environment.acceptsProfiles(Profiles.of("dev"))){
            throw new OrderBusinessException("未开通支付");
        }
        LocalDateTime now=LocalDateTime.now();
        if(orderMapper.demoPayment(id,BaseContext.getCurrentId(),now,now.minusMinutes(15))==0){
            throw new OrderBusinessException("订单已过期或状态已变化");
        }
        Map<String,Object> notice=new HashMap<>();
        notice.put("type",1);
        notice.put("orderId",id);
        notice.put("content","您有新的待接订单");
        webSocketServer.sendToAllClient(JSON.toJSONString(notice));
    }

    @Override
    public PageResult conditionSearch(OrdersPageQueryDTO query){
        int size=query.getPageSize()>0?Math.min(100,query.getPageSize()):10;
        PageHelper.startPage(Math.max(1,query.getPage()),size);
        List<Orders> orders=orderMapper.conditionSearch(query);
        long total=new PageInfo<>(orders).getTotal();
        return new PageResult(total,buildOrderViews(orders));
    }

    private List<OrderVO> buildOrderViews(List<Orders> orders){
        List<OrderVO> result=new ArrayList<>();
        if(orders.isEmpty()){
            return result;
        }
        List<Long> ids=orders.stream().map(Orders::getId).collect(Collectors.toList());
        Map<Long,List<OrderDetail>> details=orderDetailMapper.listByOrderIds(ids).stream()
                .collect(Collectors.groupingBy(OrderDetail::getOrderId));
        for(Orders order:orders){
            OrderVO vo=new OrderVO();
            BeanUtils.copyProperties(order,vo);
            List<OrderDetail> lines=details.getOrDefault(order.getId(),Collections.emptyList());
            vo.setOrderDetailList(lines);
            vo.setOrderDishes(lines.stream().map(line->line.getName()+" × "+line.getNumber())
                    .collect(Collectors.joining("；")));
            result.add(vo);
        }
        return result;
    }

    @Override
    public OrderVO details(Long id){
        Orders order=orderMapper.getById(id);
        if(order==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        return buildOrderViews(Collections.singletonList(order)).get(0);
    }

    @Override
    public OrderStatisticsVO statistics(){
        return orderMapper.statistics();
    }

    @Override
    public void confirm(Long id){
        if(orderMapper.confirm(id)!=1){
            throw new OrderBusinessException("订单未支付或已处理，请刷新");
        }
    }

    @Override
    public void delivery(Long id){
        if(orderMapper.delivery(id)!=1){
            throw new OrderBusinessException("订单不在待派送状态，请刷新");
        }
    }

    @Override
    public void complete(Long id){
        if(orderMapper.complete(id,LocalDateTime.now())!=1){
            throw new OrderBusinessException("订单不在派送中，请刷新");
        }
    }
}
