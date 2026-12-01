package com.evilcat.scrapbook.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.evilcat.scrapbook.common.BusinessException;
import com.evilcat.scrapbook.config.AppProperties;

/**
 * 本地文件存储：保存在 app.upload.dir 下，按年月分目录；对外通过 /uploads/** 访问。
 * 后期要换对象存储，只需要改这一个类。
 */
@Service
public class StorageService {

    /** 保存后的文件信息。 */
    public record StoredFile(String url, String filename, long size, String contentType) {
    }

    private static final Pattern DATA_URL = Pattern.compile("^data:image/(\\w+);base64,(.+)$", Pattern.DOTALL);
    private static final Pattern SVG_DANGER = Pattern.compile("<script|javascript:|on(load|error|click|mouseover)\\s*=",
            Pattern.CASE_INSENSITIVE);

    private final AppProperties props;
    private final Path root;

    public StorageService(AppProperties props) {
        this.props = props;
        this.root = Paths.get(props.upload().dir()).toAbsolutePath().normalize();
    }

    public Path root() {
        return root;
    }

    public StoredFile store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("没有选择文件");
        }
        if (file.getSize() > props.upload().maxSize()) {
            throw new BusinessException("文件太大了，最多 " + (props.upload().maxSize() / 1024 / 1024) + "MB");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String ext = extension(original);
        if (!allowed(ext)) {
            throw new BusinessException("不支持的文件类型：." + ext);
        }
        if ("svg".equals(ext)) {
            String text = new String(file.getBytes(), StandardCharsets.UTF_8);
            if (SVG_DANGER.matcher(text).find()) {
                throw new BusinessException("SVG 里不能带脚本");
            }
        }
        return write(file.getInputStream(), ext, file.getContentType());
    }

    /** 保存前端传来的 data URL 图片（手账编辑器导出的预览图）。 */
    public StoredFile storeDataUrl(String dataUrl) {
        if (!StringUtils.hasText(dataUrl)) {
            throw new BusinessException("图片数据是空的");
        }
        Matcher m = DATA_URL.matcher(dataUrl.trim());
        if (!m.matches()) {
            throw new BusinessException("图片数据格式不对");
        }
        String subtype = m.group(1).toLowerCase(Locale.ROOT);
        String ext = "jpg".equals(subtype) ? "jpeg" : subtype;
        if (!allowed(ext)) {
            throw new BusinessException("不支持的图片类型：" + subtype);
        }
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(m.group(2));
        } catch (IllegalArgumentException e) {
            throw new BusinessException("图片数据解析失败");
        }
        if (bytes.length > props.upload().maxSize()) {
            throw new BusinessException("图片太大了");
        }
        try (InputStream in = new java.io.ByteArrayInputStream(bytes)) {
            return write(in, ext, "image/" + subtype);
        } catch (IOException e) {
            throw new BusinessException("图片保存失败");
        }
    }

    private StoredFile write(InputStream in, String ext, String contentType) throws IOException {
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        Path dir = root.resolve(month);
        Files.createDirectories(dir);
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path target = dir.resolve(filename);
        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        return new StoredFile("/uploads/" + month + "/" + filename, filename, Files.size(target), contentType);
    }

    private boolean allowed(String ext) {
        List<String> list = props.upload().allowedExtensions();
        return StringUtils.hasText(ext) && list.stream().anyMatch(e -> e.equalsIgnoreCase(ext));
    }

    private static String extension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot < 0 ? "" : filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
