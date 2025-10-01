package capstone.dhop.site.controller;

import capstone.dhop.site.exception.ErrorConstant;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Comparator;

@RestController
@RequiredArgsConstructor
@RequestMapping("/utils")
@Tag(name = "Utils Controller")
public class UtilsController {

    @GetMapping("/error-readme")
    public void exportErrorCodeToReadme(HttpServletResponse response) {
        response.setContentType("text/markdown; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"ERRORS.md\"");

        try (PrintWriter writer = response.getWriter()) {
            writer.write("# Error Codes\n\n");
            writer.println("| Code | Message | Status |");
            writer.println("|------|---------|--------|");

            Arrays.stream(ErrorConstant.values())
                    .sorted(Comparator.comparingInt(ErrorConstant::getCode))
                    .forEach(error -> writer.println(
                            "| " + error.getCode() + " | \"" + error.getMessage() + "\" | " + error.getStatus().name() + " |"
                    ));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
