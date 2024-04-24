package com.wanda.epc.service;

import com.wanda.epc.config.IotdbUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.iotdb.session.pool.SessionDataSetWrapper;
import org.apache.iotdb.tsfile.read.common.Field;
import org.apache.iotdb.tsfile.read.common.RowRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 查询数据
 *
 * @author abao
 * @since 2024/4/23
 */
@Slf4j
@Service
public class QueryDataService {
    @Autowired
    private IotdbUtil iotdbUtil;

    public Object getEnergyConsumptionInTheLastHour(String eqId, String point, String startTime, String endTime) {
        //调试
        //String sql = "select " + point + " as value from root.wd.electric_original.pjPG_441577883.eq" + eqId + " where time >=" + startTime + " and time <" + endTime + " order by time desc";
        String sql = "select " + point + " as value from root.wd." + eqId+" where time >=" + startTime + " and time <" + endTime + " order by time desc";;
        log.info(sql);
        List<Map<String, Object>> data = getIotLastData(sql);
        Double startValue = (Double) data.get(0).get("value");
        Double endValue = (Double) data.get(data.size() - 1).get("value");
        return startValue - endValue;
    }


    /**
     * 查询单个数据
     *
     * @param eqId
     * @param point
     * @return
     */
    public Object getParamValue(String eqId, String point) {
        //调试
        //String sql = "select " + point + " as value from root.wd.electric_original.pjPG_441577883.eq" + eqId + " order by time desc limit 1";
        String sql = "select " + point + " as value from root.wd." + eqId+" order by time desc limit 1";
        log.info(sql);
        List<Map<String, Object>> data = getIotLastData(sql);
        return data.get(0).get("value");
    }


    /**
     * 查询单个数据
     *
     * @param sql
     * @return
     */
    public List<Map<String, Object>> getIotLastData(String sql) {
        List<Map<String, Object>> result = new ArrayList<>();
        try (SessionDataSetWrapper sessionDataSetWrapper = iotdbUtil.query(sql)) {
            while (sessionDataSetWrapper.hasNext()) {
                RowRecord next = sessionDataSetWrapper.next();
                List<Field> fields = next.getFields();
                Map<String, Object> map = new HashMap<>(16);
                map.put("time", new Date(next.getTimestamp()));
                map.put("value", Double.valueOf(fields.get(0).getStringValue()));
                result.add(map);
            }
        } catch (Exception e) {
            log.error("查询iotdb数据库失败, sql[{}]", sql, e);
        }
        return result;
    }
}
