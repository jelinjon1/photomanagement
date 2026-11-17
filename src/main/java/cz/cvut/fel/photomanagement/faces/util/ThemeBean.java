/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cz.cvut.fel.photomanagement.faces.util;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import java.io.Serializable;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 *
 * @author jelinjon
 */
@Named
@ViewScoped
public class ThemeBean implements Serializable {

    private final String COOKIE_NAME = "app_theme";

    private static final long serialVersionUID = 1L;
    private static final Logger log = Logger.getLogger(ThemeBean.class.getName());
    private String current;
    private long timestamp = System.currentTimeMillis();

    // TODO add more themes
    private static final Set<String> ALLOWED = Set.of("default", "kodama");

    @PostConstruct
    void init() {
        Map<String, Object> cookieMap = FacesContext.getCurrentInstance().getExternalContext().getRequestCookieMap();

        if (cookieMap.containsKey(COOKIE_NAME)) {
            Cookie themeCookie = (Cookie) cookieMap.get(COOKIE_NAME);
            this.current = themeCookie.getValue();
        } else {
            this.current = "default";
        }
    }

    public void saveToCookies() {
        if (!ALLOWED.contains(current)) {
            return;
        }

        FacesContext facesContext = FacesContext.getCurrentInstance();
        ExternalContext externalContext = facesContext.getExternalContext();

        Cookie themeCookie = new Cookie(COOKIE_NAME, this.current);
        themeCookie.setMaxAge(60 * 60 * 24 * 365);
        themeCookie.setPath(externalContext.getRequestContextPath());

        HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();
        response.addCookie(themeCookie);
        this.timestamp = System.currentTimeMillis();
    }

    public String getCurrent() {
        return current;
    }

    public void setCurrent(String current) {
        this.current = current;
    }

    public Set<String> getOptions() {
        return ALLOWED;
    }

    public long getTimestamp() {
        return timestamp;
    }

}
