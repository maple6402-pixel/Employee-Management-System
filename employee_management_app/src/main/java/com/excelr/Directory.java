package com.excelr;

import java.security.Principal;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
class Directory {
    private final Employees employees;
    private final Accounts accounts;
    private final BCryptPasswordEncoder encoder;

    Directory(Employees employees, Accounts accounts, BCryptPasswordEncoder encoder) {
        this.employees = employees;
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @GetMapping("/csrf") Map<String,String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken());
    }

    record Signup(@Email @NotBlank @Size(max=150) String email,
                  @NotBlank @Size(min=8,max=72) String password) {}

    @PostMapping("/register") void register(@Valid @RequestBody Signup input) {
        if (input.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Account a = new Account();
        a.email = input.email().toLowerCase(Locale.ROOT);
        if (accounts.existsById(a.email)) throw new ResponseStatusException(HttpStatus.CONFLICT);
        a.hash = encoder.encode(input.password());
        accounts.save(a);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    void duplicate() {}

    record Details(@NotBlank @Size(max=80) String name,
                   @Email @NotBlank @Size(max=150) String email,
                   @NotBlank @Size(max=60) String department,
                   @NotBlank @Size(max=80) String roleTitle,
                   @NotNull @Pattern(regexp="Active|On leave|Inactive") String status) {}

    @GetMapping("/employees") Map<String,Object> list(Principal user) {
        return Map.of("manager", user.getName(), "people", employees.findByManagerOrderByIdDesc(user.getName()));
    }

    private Employee owned(Long id, Principal user) {
        return employees.findByIdAndManager(id,user.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/employees") Employee create(@Valid @RequestBody Details data, Principal user) {
        Employee e = new Employee();
        e.manager = user.getName();
        return save(e,data);
    }

    @PutMapping("/employees/{id}") Employee edit(@PathVariable Long id, @Valid @RequestBody Details data, Principal user) {
        return save(owned(id,user),data);
    }

    private Employee save(Employee e, Details d) {
        e.name = d.name().strip();
        e.email = d.email().toLowerCase(Locale.ROOT);
        e.department = d.department().strip();
        e.roleTitle = d.roleTitle().strip();
        e.status = d.status();
        return employees.save(e);
    }

    @DeleteMapping("/employees/{id}") void delete(@PathVariable Long id, Principal user) {
        employees.delete(owned(id,user));
    }
}
