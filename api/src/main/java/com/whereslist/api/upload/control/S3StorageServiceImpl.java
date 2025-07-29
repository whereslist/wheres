package com.whereslist.api.upload.control;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
@Profile("prod")
public class S3StorageServiceImpl {

}
