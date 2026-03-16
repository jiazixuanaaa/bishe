package com.vaccine.controller;

import com.vaccine.common.result.Result;
import com.vaccine.model.vo.VaccineStockVO;
import com.vaccine.service.VaccineInventoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 疫苗库存控制器
 */
@Api(tags = "疫苗库存管理")
@RestController
@RequestMapping("/api/inventory")
public class VaccineInventoryController {

    @Autowired
    private VaccineInventoryService inventoryService;

    @ApiOperation("查询门诊的疫苗库存列表")
    @GetMapping("/clinic/{clinicId}")
    public Result<List<VaccineStockVO>> getClinicStock(
            @ApiParam("门诊ID") @PathVariable Long clinicId) {
        List<VaccineStockVO> stockList = inventoryService.getClinicStock(clinicId);
        return Result.ok(stockList);
    }

    @ApiOperation("查询指定门诊和疫苗的库存")
    @GetMapping("/clinic/{clinicId}/vaccine/{vaccineId}")
    public Result<VaccineStockVO> getVaccineStock(
            @ApiParam("门诊ID") @PathVariable Long clinicId,
            @ApiParam("疫苗ID") @PathVariable Long vaccineId) {
        VaccineStockVO stock = inventoryService.getVaccineStock(clinicId, vaccineId);
        return Result.ok(stock);
    }

    @ApiOperation("检查库存是否充足")
    @GetMapping("/check")
    public Result<Boolean> checkStockAvailable(
            @ApiParam("门诊ID") @RequestParam Long clinicId,
            @ApiParam("疫苗ID") @RequestParam Long vaccineId,
            @ApiParam("需要数量") @RequestParam(defaultValue = "1") Integer quantity) {
        boolean available = inventoryService.checkStockAvailable(clinicId, vaccineId, quantity);
        return Result.ok(available);
    }

    @ApiOperation("查询所有门诊的库存汇总")
    @GetMapping("/all")
    public Result<List<VaccineStockVO>> getAllStock() {
        List<VaccineStockVO> stockList = inventoryService.getAllStock();
        return Result.ok(stockList);
    }
}
