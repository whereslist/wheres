package com.whereslist.api.language.boundary;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LanguageController {

    @GetMapping("/public/languages/change-language")
    public ResponseEntity<Void> changeLanguage(@RequestParam("lang") String lang) {
        return ResponseEntity.ok().build();
    }

}
