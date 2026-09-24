package com.sitebuilder.backend.web;

import com.sitebuilder.backend.service.ProductService;
import com.sitebuilder.backend.web.dto.Dtos.ImportJobDto;
import com.sitebuilder.backend.web.dto.Dtos.ProductDetailDto;
import com.sitebuilder.backend.web.dto.Dtos.ProductListItemDto;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sites/{siteSlug}/products")
public class ProductsController {

  private final ProductService products;

  public ProductsController(ProductService products) {
    this.products = products;
  }

  @GetMapping
  public ApiResponse<List<ProductListItemDto>> list(@PathVariable String siteSlug) {
    return ApiResponse.ok(products.listPublic(siteSlug));
  }

  @GetMapping("/{productSlug}")
  public ResponseEntity<ApiResponse<ProductDetailDto>> detail(
      @PathVariable String siteSlug, @PathVariable String productSlug) {
    try {
      return ResponseEntity.ok(ApiResponse.ok(products.getPublic(siteSlug, productSlug)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.notFound().build();
    }
  }
}
