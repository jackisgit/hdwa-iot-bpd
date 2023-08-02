package com.wanda.epc.device;

import com.wanda.epc.param.DeviceMessage;
import com.wanda.epc.util.DAPCUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;
import java.util.Arrays;

/**
 * @author liurs
 * @version 1.0
 * @project iot_epc
 * @description 奥特斯直梯
 * @date 2023/1/17 14:28:34
 */

@Slf4j
@Service(value = "OtisTcpZT")
public class OtisTcpZT extends BaseDevice {

    private ModbusTcp modbusTcp = new ModbusTcp();

    private int modbusAddr = 1;

    private final static Logger logger = LoggerFactory.getLogger(CommonDevice.class);

    private InetSocketAddress socketAddress;

    private SocketChannel sckChannel;

    @Autowired
    private TcpClientCommunicator communicator;

    @Override
    public void sendMessage(DeviceMessage dm) {
        //更新redis

        //如果数据变化则，发送emqx
        if (dm != null) {
            commonDevice.sendMessage(dm);
        }
    }

    @Override
    public boolean processData() throws Exception {
        if (modbusAddr > 2)
            modbusAddr = 1;
        byte[] receiveBuff = (byte[]) null;
        byte[] msgbuff = (byte[]) null;
        try {
            receiveBuff = communicator.writeAndReadBuffer(this.modbusTcp.sendReadBuff(this.modbusAddr, 3, 0, 120), true);
            msgbuff = this.modbusTcp.parseReceiveBuff(this.modbusAddr, 3, 240, receiveBuff);
            logger.info("msgbuff: " + DAPCUtil.toHex(msgbuff));
            if (msgbuff != null) {
                int len = msgbuff.length;

                System.err.println(Arrays.toString(msgbuff));

                if (len % 10 == 0) {
                    for (int i = 0; i < len; ) {
//                        String YXZT = "0", GZZT = "0", SXZT = "0", LC = "0", XTZT = "0";
                        byte[] jxbuff = new byte[10];
                        System.arraycopy(msgbuff, i, jxbuff, 0, 10);

                        System.err.println(Arrays.toString(jxbuff));

                    }
                }
                modbusAddr++;
            }
        } catch (Exception e) {
            logger.error(this.modbusAddr + "采集失败", e);
        }
        return false;
    }

    public static String ascii2String(String ASCIIs) {
        String[] ASCIIss = ASCIIs.split(",");
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < ASCIIss.length; i++)
            sb.append(ascii2Char(Integer.parseInt(ASCIIss[i])));
        return sb.toString();
    }

    public static char ascii2Char(int ASCII) {
        return (char) ASCII;
    }


    @Override
    public void dispatchCommand(String meter, Integer funcid, String value, String message) throws Exception {
    }

    @Override
    public boolean processData(String... obj) throws Exception {
        return false;
    }
}
