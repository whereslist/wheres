package com.wheres.api.locality.infrastructure.rest;

import com.wheres.api.locality.infrastructure.presenter.LocalityPresenter;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/localities")
public class LocalityController {
    private final LocalityPresenter localityPresenter;

    public LocalityController(LocalityPresenter localityPresenter) {
        this.localityPresenter = localityPresenter;
    }

}
