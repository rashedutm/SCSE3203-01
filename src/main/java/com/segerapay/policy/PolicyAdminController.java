package com.segerapay.policy;

import com.segerapay.common.auth.CurrentUser;
import com.segerapay.common.auth.Role;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PolicyAdminController {
    private final ProductService productService;
    private final CharityService charityService;

    public PolicyAdminController(ProductService productService, CharityService charityService) {
        this.productService = productService;
        this.charityService = charityService;
    }

    @ModelAttribute
    public void common(Model model) {
        model.addAttribute("types", ProductType.values());
        model.addAttribute("riskLevels", InvestmentRisk.values());
    }

    @GetMapping("/admin/products")
    public String products(@RequestParam(required = false) String q,
                           @RequestParam(required = false) Boolean active, Model model) {
        model.addAttribute("products", productService.search(q, active));
        model.addAttribute("totalProducts", productService.findAll().size());
        model.addAttribute("activeProducts", productService.findActive().size());
        model.addAttribute("q", q);
        model.addAttribute("active", active);
        return "policy/products";
    }

    @GetMapping("/admin/products/new")
    public String newProduct(Model model) {
        model.addAttribute("form", new ProductForm());
        model.addAttribute("editId", null);
        return "policy/product-form";
    }

    @PostMapping("/admin/products/new")
    public String createProduct(@Valid @ModelAttribute("form") ProductForm form, BindingResult result,
                                HttpSession session, Model model, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        if (result.hasErrors()) {
            model.addAttribute("editId", null);
            return "policy/product-form";
        }
        ReinvestmentProduct product = productService.create(form);
        flash.addFlashAttribute("success", product.getName() + " added to the product catalogue.");
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/products/{id}/edit")
    public String editProduct(@PathVariable String id, Model model) {
        ReinvestmentProduct product = findProduct(id);
        ProductForm form = new ProductForm();
        form.setName(product.getName());
        form.setType(product.getType());
        form.setExpectedReturn(product.getExpectedReturn());
        form.setMinimumAmount(product.getMinimumAmount());
        form.setRiskLevel(product.getRiskLevel());
        form.setDescription(product.getDescription());
        model.addAttribute("form", form);
        model.addAttribute("editId", id);
        return "policy/product-form";
    }

    @PostMapping("/admin/products/{id}/edit")
    public String updateProduct(@PathVariable String id, @Valid @ModelAttribute("form") ProductForm form,
                                BindingResult result, HttpSession session, Model model, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        ReinvestmentProduct product = findProduct(id);
        if (result.hasErrors()) {
            model.addAttribute("editId", id);
            return "policy/product-form";
        }
        productService.update(product, form);
        flash.addFlashAttribute("success", product.getName() + " updated.");
        return "redirect:/admin/products";
    }

    @PostMapping("/admin/products/{id}/deactivate")
    public String deactivateProduct(@PathVariable String id, HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        ReinvestmentProduct product = findProduct(id);
        productService.setActive(product, false);
        flash.addFlashAttribute("success", product.getName() + " deactivated.");
        return "redirect:/admin/products";
    }

    @PostMapping("/admin/products/{id}/activate")
    public String activateProduct(@PathVariable String id, HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        ReinvestmentProduct product = findProduct(id);
        productService.setActive(product, true);
        flash.addFlashAttribute("success", product.getName() + " activated.");
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/charities")
    public String charities(@RequestParam(required = false) String q,
                            @RequestParam(required = false) Boolean active, Model model) {
        model.addAttribute("charities", charityService.search(q, active));
        model.addAttribute("totalCharities", charityService.findAll().size());
        model.addAttribute("activeCharities", charityService.findActive().size());
        model.addAttribute("q", q);
        model.addAttribute("active", active);
        return "policy/charities";
    }

    @GetMapping("/admin/charities/new")
    public String newCharity(Model model) {
        model.addAttribute("form", new CharityForm());
        model.addAttribute("editId", null);
        return "policy/charity-form";
    }

    @PostMapping("/admin/charities/new")
    public String createCharity(@Valid @ModelAttribute("form") CharityForm form, BindingResult result,
                                HttpSession session, Model model, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        if (result.hasErrors()) {
            model.addAttribute("editId", null);
            return "policy/charity-form";
        }
        Charity charity = charityService.create(form);
        flash.addFlashAttribute("success", charity.getName() + " approved and added to the charity catalogue.");
        return "redirect:/admin/charities";
    }

    @GetMapping("/admin/charities/{id}/edit")
    public String editCharity(@PathVariable String id, Model model) {
        Charity charity = findCharity(id);
        CharityForm form = new CharityForm();
        form.setName(charity.getName());
        form.setRegistrationNumber(charity.getRegistrationNumber());
        form.setCategory(charity.getCategory());
        form.setLocation(charity.getLocation());
        form.setDescription(charity.getDescription());
        model.addAttribute("form", form);
        model.addAttribute("editId", id);
        return "policy/charity-form";
    }

    @PostMapping("/admin/charities/{id}/edit")
    public String updateCharity(@PathVariable String id, @Valid @ModelAttribute("form") CharityForm form,
                                BindingResult result, HttpSession session, Model model, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        Charity charity = findCharity(id);
        if (result.hasErrors()) {
            model.addAttribute("editId", id);
            return "policy/charity-form";
        }
        charityService.update(charity, form);
        flash.addFlashAttribute("success", charity.getName() + " updated.");
        return "redirect:/admin/charities";
    }

    @PostMapping("/admin/charities/{id}/deactivate")
    public String deactivateCharity(@PathVariable String id, HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        Charity charity = findCharity(id);
        charityService.setActive(charity, false);
        flash.addFlashAttribute("success", charity.getName() + " deactivated.");
        return "redirect:/admin/charities";
    }

    @PostMapping("/admin/charities/{id}/activate")
    public String activateCharity(@PathVariable String id, HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        Charity charity = findCharity(id);
        charityService.setActive(charity, true);
        flash.addFlashAttribute("success", charity.getName() + " activated and restored to the approved catalogue.");
        return "redirect:/admin/charities";
    }

    private ReinvestmentProduct findProduct(String id) {
        return productService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " not found"));
    }

    private Charity findCharity(String id) {
        return charityService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Charity " + id + " not found"));
    }
}
