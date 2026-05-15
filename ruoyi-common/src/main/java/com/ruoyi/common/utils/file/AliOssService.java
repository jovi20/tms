package com.ruoyi.common.utils.file;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectResult;
import com.ruoyi.common.config.AliOssConfig;
import com.ruoyi.common.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.UUID;

/**
 * 阿里云OSS文件上传服务
 * 
 * @author ruoyi
 */
@Service
public class AliOssService
{
    private static final Logger log = LoggerFactory.getLogger(AliOssService.class);

    @Autowired
    private AliOssConfig aliOssConfig;

    /**
     * 上传文件到OSS
     * 
     * @param file 上传的文件
     * @param companyId 公司ID
     * @param employeeId 员工ID
     * @return 文件访问URL
     */
    public String uploadFile(MultipartFile file, String companyId, String employeeId)
    {
        if (file == null || file.isEmpty())
        {
            throw new ServiceException("上传文件不能为空");
        }

        // 检查文件大小
        long maxSize = aliOssConfig.getMaxSize() * 1024L; // 转换为字节
        if (file.getSize() > maxSize)
        {
            throw new ServiceException("文件大小不能超过 " + aliOssConfig.getMaxSize() + "KB");
        }

        OSS ossClient = null;
        try
        {
            // 创建OSS客户端
            ossClient = new OSSClientBuilder().build(
                aliOssConfig.getEndpoint(),
                aliOssConfig.getAccessKeyId(),
                aliOssConfig.getAccessKeySecret()
            );

            // 生成文件名（使用UUID避免重复）
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains("."))
            {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString().replace("-", "") + extension;

            // 设置上传路径：/reimb-server/receipt/公司id/员工id/年/月/日/
            java.util.Date now = new java.util.Date();
            java.text.SimpleDateFormat yearFormat = new java.text.SimpleDateFormat("yyyy");
            java.text.SimpleDateFormat monthFormat = new java.text.SimpleDateFormat("MM");
            java.text.SimpleDateFormat dayFormat = new java.text.SimpleDateFormat("dd");
            
            String year = yearFormat.format(now);
            String month = monthFormat.format(now);
            String day = dayFormat.format(now);
            
            String objectName = "reimb-server/receipt/" + companyId + "/" + employeeId + "/" + year + "/" + month + "/" + day + "/" + fileName;

            // 设置元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());

            // 上传文件
            InputStream inputStream = file.getInputStream();
            PutObjectResult putObjectResult = ossClient.putObject(
                aliOssConfig.getBucket(),
                objectName,
                inputStream,
                metadata
            );

            log.info("文件上传成功，ETag: {}", putObjectResult.getETag());

            // 生成永久访问URL（公共读权限，直接返回对象URL）
            String url = "https://" + aliOssConfig.getBucket() + "." + aliOssConfig.getEndpoint() + "/" + objectName;
            
            return url;
        }
        catch (IOException e)
        {
            log.error("文件上传失败", e);
            throw new ServiceException("文件上传失败：" + e.getMessage());
        }
        finally
        {
            if (ossClient != null)
            {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 批量上传文件
     * 
     * @param files 上传的文件数组
     * @param companyId 公司ID
     * @param employeeId 员工ID
     * @return 文件访问URL数组
     */
    public String[] uploadFiles(MultipartFile[] files, String companyId, String employeeId)
    {
        if (files == null || files.length == 0)
        {
            throw new ServiceException("上传文件不能为空");
        }

        String[] urls = new String[files.length];
        for (int i = 0; i < files.length; i++)
        {
            urls[i] = uploadFile(files[i], companyId, employeeId);
        }
        return urls;
    }
}
