package com.example.shinsei.controller;

import com.example.shinsei.dto.RequestTypeForm;
import com.example.shinsei.dto.RequestTypeResponse;
import com.example.shinsei.service.RequestTypeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/request-types")
public class RequestTypeController {

    private final RequestTypeService requestTypeService;

    public RequestTypeController(RequestTypeService requestTypeService) {
        this.requestTypeService = requestTypeService;
    }

    @GetMapping
    public List<RequestTypeResponse> list() {
        return requestTypeService.findAll();
    }

    @GetMapping("/{id}")
    public RequestTypeResponse detail(@PathVariable Long id) {
        return requestTypeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RequestTypeResponse create(@Valid @RequestBody RequestTypeForm form) {
        return requestTypeService.create(form);
    }

    @PostMapping("/{id}/update")
    public RequestTypeResponse update(@PathVariable Long id, @Valid @RequestBody RequestTypeForm form) {
        return requestTypeService.update(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        requestTypeService.delete(id);
    }
}
