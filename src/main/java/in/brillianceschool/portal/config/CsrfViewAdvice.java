package in.brillianceschool.portal.config;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CsrfViewAdvice {

    @ModelAttribute
    public void resolveCsrfTokenBeforeRendering(CsrfToken csrfToken) {
        if (csrfToken != null) {
            csrfToken.getToken();
        }
    }
}