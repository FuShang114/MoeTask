package com.loopmemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.loopmemo.model.UploadFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 上传文件Mapper接口
 */
@Mapper
public interface UploadFileMapper extends BaseMapper<UploadFile> {
    
    @Select("SELECT * FROM upload_files WHERE file_identifier = #{fileIdentifier} LIMIT 1")
    UploadFile selectByFileIdentifier(String fileIdentifier);
    
    @Select("SELECT * FROM upload_files WHERE file_name = #{fileName} AND file_size = #{fileSize} AND file_hash = #{fileHash} LIMIT 1")
    UploadFile selectByFileNameAndFileSizeAndFileHash(String fileName, Long fileSize, String fileHash);
}

