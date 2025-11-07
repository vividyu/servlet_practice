package com.example.resource.util;

import javax.servlet.http.Part;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件工具类
 * 处理文件上传、下载、删除等操作
 */
public class FileUtil {

    // 文件上传基础路径
    private static final String UPLOAD_BASE_PATH = "uploads";

    /**
     * 处理文件上传
     * @param part 上传的文件部分
     * @param uploadPath 上传目录的绝对路径
     * @return 保存的文件相对路径
     * @throws IOException
     */
    public static String uploadFile(Part part, String uploadPath) throws IOException {
        if (part == null || part.getSize() == 0) {
            return null;
        }

        // 获取原始文件名
        String fileName = getFileName(part);
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }

        // 生成唯一文件名（保留原扩展名）
        String extension = getFileExtension(fileName);
        String uniqueFileName = UUID.randomUUID().toString() + extension;

        // 确保上传目录存在
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 保存文件
        String filePath = uploadPath + File.separator + uniqueFileName;
        part.write(filePath);

        // 返回相对路径
        return uniqueFileName;
    }

    /**
     * 从 Part 中提取文件名
     * @param part 上传的文件部分
     * @return 文件名
     */
    private static String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        if (contentDisposition != null) {
            for (String token : contentDisposition.split(";")) {
                if (token.trim().startsWith("filename")) {
                    return token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
                }
            }
        }
        return null;
    }

    /**
     * 获取文件扩展名
     * @param fileName 文件名
     * @return 扩展名（包含点）
     */
    private static String getFileExtension(String fileName) {
        int lastIndexOf = fileName.lastIndexOf(".");
        if (lastIndexOf == -1) {
            return "";
        }
        return fileName.substring(lastIndexOf);
    }

    /**
     * 删除文件
     * @param filePath 文件路径
     * @return 是否删除成功
     */
    public static boolean deleteFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        File file = new File(filePath);
        if (file.exists() && file.isFile()) {
            return file.delete();
        }
        return false;
    }

    /**
     * 读取文件内容
     * @param filePath 文件路径
     * @return 字节数组
     * @throws IOException
     */
    public static byte[] readFile(String filePath) throws IOException {
        return Files.readAllBytes(Paths.get(filePath));
    }

    /**
     * 获取文件 MIME 类型
     * @param fileName 文件名
     * @return MIME 类型
     */
    public static String getMimeType(String fileName) {
        String extension = getFileExtension(fileName).toLowerCase();
        switch (extension) {
            case ".pdf":
                return "application/pdf";
            case ".doc":
                return "application/msword";
            case ".docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case ".xls":
                return "application/vnd.ms-excel";
            case ".xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case ".zip":
                return "application/zip";
            case ".jpg":
            case ".jpeg":
                return "image/jpeg";
            case ".png":
                return "image/png";
            case ".gif":
                return "image/gif";
            default:
                return "application/octet-stream";
        }
    }
}
