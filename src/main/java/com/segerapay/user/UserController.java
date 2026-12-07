package com.segerapay.user;

import com.segerapay.common.auth.CurrentUser;
import com.segerapay.common.auth.Role;
import com.segerapay.common.auth.SessionUser;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Objects;

@Controller
public class UserController {

    private static final List<Role> STAFF_ROLES =
            List.of(Role.CLAIMS_OFFICER, Role.FINANCE_OFFICER, Role.ADMIN);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registrationForm(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "user/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form,
                           BindingResult result, RedirectAttributes flash) {
        if (!Objects.equals(form.getPassword(), form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match.");
        }
        if (result.hasErrors()) {
            return "user/register";
        }

        try {
            userService.registerCustomer(form.getName(), form.getEmail(), form.getPhone(), form.getPassword());
        } catch (IllegalArgumentException exception) {
            result.rejectValue("email", "registration.failed", exception.getMessage());
            return "user/register";
        }

        flash.addFlashAttribute("success", "Your account has been created. You can log in now.");
        return "redirect:/login";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        SessionUser currentUser = CurrentUser.get(session);
        UserAccount account = userService.findByEmail(currentUser.email()).orElseThrow();
        addProfileForms(model, new ProfileForm(account.name(), account.phone()), new PasswordForm(), account.email());
        return "user/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm form,
                                BindingResult result, HttpSession session,
                                Model model, RedirectAttributes flash) {
        SessionUser currentUser = CurrentUser.get(session);
        if (result.hasErrors()) {
            addProfileForms(model, form, new PasswordForm(), currentUser.email());
            return "user/profile";
        }

        try {
            UserAccount updated = userService.updateProfile(currentUser.email(), form.getName(), form.getPhone());
            session.setAttribute(SessionUser.SESSION_KEY,
                    new SessionUser(currentUser.id(), updated.name(), currentUser.email(), currentUser.role()));
        } catch (IllegalArgumentException exception) {
            result.reject("profile.update.failed", exception.getMessage());
            addProfileForms(model, form, new PasswordForm(), currentUser.email());
            return "user/profile";
        }

        flash.addFlashAttribute("success", "Profile details updated.");
        return "redirect:/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(@Valid @ModelAttribute("passwordForm") PasswordForm form,
                                 BindingResult result, HttpSession session,
                                 Model model, RedirectAttributes flash) {
        SessionUser currentUser = CurrentUser.get(session);
        if (!Objects.equals(form.getNewPassword(), form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match.");
        }
        if (result.hasErrors()) {
            addProfileForms(model, currentProfileForm(currentUser), form, currentUser.email());
            return "user/profile";
        }

        try {
            userService.changePassword(currentUser.email(), form.getCurrentPassword(), form.getNewPassword());
        } catch (IllegalArgumentException exception) {
            result.rejectValue("currentPassword", "password.change.failed", exception.getMessage());
            addProfileForms(model, currentProfileForm(currentUser), form, currentUser.email());
            return "user/profile";
        }

        flash.addFlashAttribute("success", "Password changed.");
        return "redirect:/profile";
    }

    @GetMapping("/admin/users")
    public String users(@RequestParam(required = false) String q,
                        @RequestParam(required = false) Role role,
                        HttpSession session, Model model) {
        CurrentUser.require(session, Role.ADMIN);
        addAdminModel(model, q, role, new StaffForm());
        return "user/admin-users";
    }

    @PostMapping("/admin/users/create")
    public String createStaff(@Valid @ModelAttribute("staffForm") StaffForm form,
                              BindingResult result, HttpSession session,
                              Model model, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        if (result.hasErrors()) {
            addAdminModel(model, null, null, form);
            return "user/admin-users";
        }

        try {
            userService.createStaff(form.getName(), form.getEmail(), form.getPhone(), form.getRole());
        } catch (IllegalArgumentException exception) {
            result.reject("staff.create.failed", exception.getMessage());
            addAdminModel(model, null, null, form);
            return "user/admin-users";
        }

        flash.addFlashAttribute("success",
                "Staff account created. Its initial password is " + UserService.DEFAULT_PASSWORD + ".");
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String changeRole(@PathVariable String id, @RequestParam Role role,
                             HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        try {
            userService.changeRole(id, role);
            flash.addFlashAttribute("success", "User role updated.");
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/toggle-status")
    public String toggleStatus(@PathVariable String id, HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        try {
            UserAccount user = userService.toggleActive(id);
            flash.addFlashAttribute("success",
                    user.active() ? "User account activated." : "User account deactivated.");
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }

    private ProfileForm currentProfileForm(SessionUser user) {
        return userService.findByEmail(user.email())
                .map(account -> new ProfileForm(account.name(), account.phone()))
                .orElseGet(ProfileForm::new);
    }

    private void addProfileForms(Model model, ProfileForm profileForm,
                                 PasswordForm passwordForm, String email) {
        model.addAttribute("profileForm", profileForm);
        model.addAttribute("passwordForm", passwordForm);
        model.addAttribute("email", email);
    }

    private void addAdminModel(Model model, String query, Role selectedRole, StaffForm staffForm) {
        model.addAttribute("users", userService.searchUsers(query, selectedRole));
        model.addAttribute("q", query);
        model.addAttribute("selectedRole", selectedRole);
        model.addAttribute("roles", Role.values());
        model.addAttribute("staffRoles", STAFF_ROLES);
        model.addAttribute("defaultPassword", UserService.DEFAULT_PASSWORD);
        model.addAttribute("staffForm", staffForm);
    }
}
