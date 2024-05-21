package com.wanda.epc.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.iotdb.session.pool.SessionDataSetWrapper;
import org.apache.iotdb.session.pool.SessionPool;
import org.apache.iotdb.tsfile.file.metadata.enums.TSDataType;
import org.apache.iotdb.tsfile.write.record.Tablet;
import org.apache.iotdb.tsfile.write.schema.MeasurementSchema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author: tangz
 * @since: 2023/3/8 11:05
 * @description:
 */
@Component
@Slf4j
public class IotdbUtil {

    @Autowired
    @Qualifier("iotdb")
    private SessionPool sessionPool;

    /**
     * description: 不指定数据类型的添加操作
     * author: zhouhong
     * @param  deviceId:节点路径如：root.a1eaKSRpRty.CA3013A303A25467
     * @param  time:时间戳
     * @param  measurements：物理量 即：属性
     * @param  values：属性值 --- 属性必须与属性值一一对应
     * @return
     */
    public void insertRecord(String deviceId, long time, List<String> measurements, List<String> values){
        try {
            if (measurements.size() == values.size()) {
                sessionPool.insertRecord(deviceId, time, measurements, values);
            }else {
                log.error("measurements 与 values 值不对应");
            }
        }catch (Exception e){
            log.error("数据插入失败,errorMessage[{}]", e.getMessage());
        }
    }

    /**
     * description: 带有数据类型的添加操作 - insertRecord没有指定类型
     * author: tangzhitao
     * @param  * @param deviceId:节点路径如：root.a1eaKSRpRty.CA3013A303A25467
     *                  time:时间戳
     *                  measurementsList：物理量 即：属性
     *                  type：数据类型： BOOLEAN((byte)0), INT32((byte)1),INT64((byte)2),FLOAT((byte)3),DOUBLE((byte)4),TEXT((byte)5),VECTOR((byte)6);
     *                  valuesList：属性值 --- 属性必须与属性值一一对应
     * @return
     */
    public void insertRecordType(String deviceId, long time, List<String> measurements, List<TSDataType> types, List<Object> values){
        try {
            if (measurements.size() == values.size()) {
                sessionPool.insertRecord(deviceId, time, measurements, types, values);
            }else {
                log.error("measurements 与 values 值不对应");
            }
        }catch (Exception e){
            log.error("数据插入失败,errorMessage[{}]", e.getMessage());
        }
    }

    /**
     * description: 批量插入
     * author: zhouhong
     */
    public void insertRecords(List<String> deviceIdList, List<Long> timeList, List<List<String>> measurementsList, List<List<String>> valuesList) {
        try {
            if (measurementsList.size() == valuesList.size()) {
                sessionPool.insertRecords(deviceIdList, timeList, measurementsList, valuesList);
            } else {
                log.error("measurementsList 与 valuesList 值不对应");
            }
        }catch (Exception e){
            log.error("数据插入失败,errorMessage[{}]", e.getMessage());
        }
    }

    /**
     * description: 批量插入
     * author: zhouhong
     */
    public void insertRecordsOfOneDevice(
            String deviceId, List<Long> timeList, List<List<String>> measurementsList,
            List<List<TSDataType>> typesList, List<List<Object>> valuesList) {
        try {
            if (measurementsList.size() == valuesList.size()) {
                sessionPool.insertRecordsOfOneDevice(deviceId, timeList, measurementsList, typesList, valuesList);
            } else {
                log.error("measurementsList 与 valuesList 值不对应");
            }
        }catch (Exception e){
            log.error("数据插入失败,errorMessage[{}]", e.getMessage());
        }
    }

    /**
     * description: 插入操作
     * author: tangzhitao
     * @param  deviceId:节点路径如：root.a1eaKSRpRty.CA3013A303A25467
     *  @param  time:时间戳
     *  @param  schemaList: 属性值 + 数据类型 例子： List<MeasurementSchema> schemaList = new ArrayList<>();  schemaList.add(new MeasurementSchema("breath", TSDataType.INT64));
     *  @param  maxRowNumber：
     * @return
     */
    public void insertTablet(String deviceId, Long time, List<MeasurementSchema> schemaList, List<Object> valueList, int maxRowNumber) {
        try {
            Tablet tablet = new Tablet(deviceId, schemaList, maxRowNumber);
            // 向iotdb里面添加数据
            int rowIndex = tablet.rowSize++;
            tablet.addTimestamp(rowIndex, time);
            for (int i = 0; i < valueList.size(); i++) {
                tablet.addValue(schemaList.get(i).getMeasurementId(), rowIndex, valueList.get(i));
            }
            if (tablet.rowSize == tablet.getMaxRowNumber()) {
                sessionPool.insertTablet(tablet, true);
                tablet.reset();
            }
            if (tablet.rowSize != 0) {
                sessionPool.insertTablet(tablet);
                tablet.reset();
            }
        }catch (Exception e){
            log.error("数据插入失败,errorMessage[{}]", e.getMessage());
        }
    }

    /**
     * description: 根据SQL查询
     * author: zhouhong
     */
    public SessionDataSetWrapper query(String sql) {
        try {
            return sessionPool.executeQueryStatement(sql);
        }catch (Exception e){
            log.error("数据查询失败", e);
            return null;
        }
    }

    /**
     * description: 删除分组 如 root.a1eaKSRpRty
     * author: zhouhong
     * @param  groupName：分组名称
     * @return
     */
    public void deleteStorageGroup(String groupName) {
        try {
            sessionPool.deleteStorageGroup(groupName);
        }catch (Exception e){
            log.error("删除分组失败,errorMessage[{}]", e.getMessage());
        }
    }

    /**
     * description: 根据分组批量删除
     * author: zhouhong
     */
    public void deleteStorageGroupList(List<String> storageGroupList) {
        try {
            sessionPool.deleteStorageGroups(storageGroupList);
        }catch (Exception e){
            log.error("批量删除分组失败,errorMessage[{}]", e.getMessage());
        }
    }


    /**
     * description: 根据Timeseries删除  如：root.a1eaKSRpRty.CA3013A303A25467.breath  （个人理解：为具体的物理量）
     * author: zhouhong
     */
    public void deleteTimeseries(String timeseries) {
        try {
            sessionPool.deleteTimeseries(timeseries);
        }catch (Exception e){
            log.error("根据timeseries删除失败,errorMessage[{}]", e.getMessage());
        }
    }

    /**
     * description: 根据Timeseries批量删除
     * author: zhouhong
     */
    public void deleteTimeserieList(List<String> timeseriesList) {
        try {
            sessionPool.deleteTimeseries(timeseriesList);
        }catch (Exception e){
            log.error("根据timeseries批量删除失败,errorMessage[{}]", e.getMessage());
        }
    }

    /**
     * description: 根据路径和结束时间删除 结束时间之前的所有数据
     * author: zhouhong
     */
    public void deleteDataByPathAndEndTime(String path, Long endTime) {
        try {
            sessionPool.deleteData(path, endTime);
        }catch (Exception e){
            log.error("根据路径和结束时间删除失败,errorMessage[{}]", e.getMessage());
        }
    }

    /**
     * description: 根据路径集合和结束时间批量删除 结束时间之前的所有数据
     * author: zhouhong
     */
    public void deleteDataByPathListAndEndTime(List<String> pathList, Long endTime) {
        try {
            sessionPool.deleteData(pathList, endTime);
        }catch (Exception e){
            log.error("根据路径集合和结束时间批量删除失败,errorMessage[{}]", e.getMessage());
        }
    }

    /**
     * description: 根据路径集合和时间段批量删除
     * author: zhouhong
     */
    public void deleteDataByPathListAndTime(List<String> pathList, Long startTime,Long endTime) {
        try {
            sessionPool.deleteData(pathList, startTime, endTime);
        }catch (Exception e){
            log.error("根据路径集合和时间段批量删除失败,errorMessage[{}]", e.getMessage());
        }

    }


}
