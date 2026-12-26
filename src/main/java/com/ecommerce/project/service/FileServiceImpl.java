package com.ecommerce.project.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {
    @Override
    public String uploadImage(String path, MultipartFile file) throws IOException {

        // file names of the original file
        String originalFileName = file.getOriginalFilename();

        //generate a unique  fileName to avoid naming conflict
        String randomId = UUID.randomUUID().toString();


        String fileName = randomId.concat(originalFileName.substring(originalFileName.lastIndexOf('.')));
        String filePath = path + File.separator + fileName;
        //mat.jpg -> 1234 -> 1234.jpg
        //cat.png ->2343 -> 2343.png


        // check the given path exists or else create it

        File folder = new File(path);
        if(!folder.exists())
            folder.mkdir();
        //upload to server -stores the image file stream into the destination
        Files.copy(file.getInputStream(), Paths.get(filePath));
        // return file
        return fileName;
    }
}
