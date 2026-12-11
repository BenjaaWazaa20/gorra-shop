
package com.gorrashop.gorra_shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.gorrashop.gorra_shop.service.ReportService;

@Controller
@RequestMapping("/admin/reports")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(
            ReportService reportService) {

        this.reportService = reportService;
    }

    @GetMapping
    public String reports(Model model) {

        model.addAttribute("sales",
                reportService.getSalesSummary());

        model.addAttribute("topProducts",
                reportService.getTopProducts());

        model.addAttribute("categorySales",
                reportService.getCategorySales());

        model.addAttribute("monthlySales",
                reportService.getMonthlySales());

        model.addAttribute("topCustomers",
                reportService.getTopCustomers());

        model.addAttribute("inventory",
                reportService.getInventorySummary());

        model.addAttribute("lowStock",
                reportService.getLowStock());

        model.addAttribute("orderStatuses",
                reportService.getOrderStatusReport());

        return "admin/reports";
    }
}
