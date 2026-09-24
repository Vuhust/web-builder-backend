package com.sitebuilder.backend.web;

import com.sitebuilder.backend.web.dto.Dtos.ProductDetailDto;
import com.sitebuilder.backend.web.dto.Dtos.ProductListItemDto;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sites/{siteSlug}/admin/products")
public class AdminProductsController {

  private final com.sitebuilder.backend.service.ProductService products;

  public AdminProductsController(com.sitebuilder.backend.service.ProductService products) {
    this.products = products;
  }

  @GetMapping
  public ApiResponse<List<ProductListItemDto>> list(@PathVariable String siteSlug) {
    return ApiResponse.ok(products.listAdmin(siteSlug));
  }

  @GetMapping("/{productSlug}")
  public ApiResponse<ProductDetailDto> detail(
      @PathVariable String siteSlug, @PathVariable String productSlug) {
    return ApiResponse.ok(products.getAdmin(siteSlug, productSlug));
  }
}
