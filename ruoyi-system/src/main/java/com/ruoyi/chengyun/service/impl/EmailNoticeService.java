package com.ruoyi.chengyun.service.impl;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import javax.net.ssl.SSLSocketFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.ruoyi.chengyun.domain.BatchSettlement;
import com.ruoyi.common.utils.StringUtils;

/**
 * 企业端邮件通知服务。
 */
@Service
public class EmailNoticeService
{
    @Value("${emailhost.account:178626880@qq.com}")
    private String account;

    @Value("${emailhost.auth-key:}")
    private String authKey;

    @Value("${emailhost.smtp-host:smtp.qq.com}")
    private String smtpHost;

    @Value("${emailhost.smtp-port:465}")
    private int smtpPort;

    public void sendBatchSettlementNotice(List<String> recipients, BatchSettlement settlement) throws Exception
    {
        if (recipients == null || recipients.isEmpty())
        {
            throw new IllegalStateException("未配置有效收件邮箱");
        }
        if (StringUtils.isEmpty(account) || StringUtils.isEmpty(authKey))
        {
            throw new IllegalStateException("未配置发件邮箱账号或授权码");
        }

        Socket smtpSocket = SSLSocketFactory.getDefault().createSocket(smtpHost, smtpPort);
        smtpSocket.setSoTimeout(15000);
        try (Socket socket = smtpSocket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)))
        {
            expect(reader, "220");
            send(writer, "EHLO reimb-server");
            expect(reader, "250");
            send(writer, "AUTH LOGIN");
            expect(reader, "334");
            send(writer, base64(account));
            expect(reader, "334");
            send(writer, base64(authKey));
            expect(reader, "235");
            send(writer, "MAIL FROM:<" + account + ">");
            expect(reader, "250");
            for (String recipient : recipients)
            {
                send(writer, "RCPT TO:<" + recipient + ">");
                expect(reader, "250", "251");
            }
            send(writer, "DATA");
            expect(reader, "354");
            writer.write(buildMessage(recipients, settlement));
            writer.write("\r\n.\r\n");
            writer.flush();
            expect(reader, "250");
            send(writer, "QUIT");
        }
    }

    private String buildMessage(List<String> recipients, BatchSettlement settlement)
    {
        String subject = "批次结算单待审核通知";
        StringBuilder body = new StringBuilder();
        body.append("<p>您好，企业端有新的批次结算单待审核。</p>");
        body.append("<p>企业：").append(nullToDash(settlement.getCompanyName())).append("</p>");
        body.append("<p>结算单号：").append(nullToDash(settlement.getSettlementNo())).append("</p>");
        body.append("<p>报销单数量：").append(settlement.getApplicationCount() == null ? 0 : settlement.getApplicationCount()).append("</p>");
        body.append("<p>报销总额：").append(formatAmount(settlement.getTotalAmount())).append("</p>");
        body.append("<p>应付金额：").append(formatAmount(settlement.getPayableAmount())).append("</p>");
        body.append("<p>请登录企业客户端进入“账单审批”处理。</p>");

        StringBuilder message = new StringBuilder();
        message.append("From: ").append(account).append("\r\n");
        message.append("To: ").append(String.join(",", recipients)).append("\r\n");
        message.append("Subject: =?UTF-8?B?").append(base64(subject)).append("?=\r\n");
        message.append("MIME-Version: 1.0\r\n");
        message.append("Content-Type: text/html; charset=UTF-8\r\n");
        message.append("Content-Transfer-Encoding: 8bit\r\n");
        message.append("\r\n");
        message.append(body);
        return message.toString();
    }

    private String formatAmount(BigDecimal amount)
    {
        return amount == null ? "0.00" : amount.setScale(2, BigDecimal.ROUND_HALF_UP).toPlainString();
    }

    private String nullToDash(String value)
    {
        return StringUtils.isEmpty(value) ? "-" : value;
    }

    private String base64(String value)
    {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private void send(BufferedWriter writer, String line) throws Exception
    {
        writer.write(line);
        writer.write("\r\n");
        writer.flush();
    }

    private void expect(BufferedReader reader, String... prefixes) throws Exception
    {
        String line;
        String last = null;
        do
        {
            line = reader.readLine();
            if (line == null)
            {
                throw new IllegalStateException("SMTP连接已关闭");
            }
            last = line;
        }
        while (line.length() > 3 && line.charAt(3) == '-');

        for (String prefix : prefixes)
        {
            if (last != null && last.startsWith(prefix))
            {
                return;
            }
        }
        throw new IllegalStateException("SMTP响应异常：" + last);
    }
}
