package org.ServicioFrontEnd.services;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;


@Data
public class GetTokenService {

    public String getAccessToken(String name) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            HttpServletRequest request = attributes.getRequest();
            String token = (String) request.getSession().getAttribute(name);
            return token != null ? token : "";
        } catch (Exception e) {
            return "";
        }
    }
}
