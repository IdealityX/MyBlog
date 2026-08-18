package com.wwl.myblog.controller;

import com.wwl.myblog.service.impl.CategoryServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wwl/category")
public class CategoryController {

    @Resource
    private CategoryServiceImpl categoryService;


}