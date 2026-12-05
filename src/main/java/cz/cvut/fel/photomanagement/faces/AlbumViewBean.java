/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cz.cvut.fel.photomanagement.faces;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import java.util.logging.Logger;

/**
 *
 * @author jelinjon
 */
@Named(value = "albumViewBean")
@RequestScoped
public class AlbumViewBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final List<String> VIEWS = List.of("priority", "gallery",
            "carousel", "shuffle", "rating", "slideshow");

    private String view = "priority";
    private int activeIndex = 0;

    private static final Logger log = Logger.getLogger(AlbumViewBean.class.getName());

    public AlbumViewBean() {
    }

    public void onTabChange(org.primefaces.event.TabChangeEvent event) {
        this.activeIndex = ((org.primefaces.component.tabview.TabView) event.getComponent()).getActiveIndex();
        this.view = VIEWS.get(activeIndex);
    }

    public String getView() {
        return view;
    }

    public void setView(String view) {
        view = view.toLowerCase();
        if (VIEWS.contains(view)) {
            this.view = view;
            this.activeIndex = VIEWS.indexOf(view);
        }
    }

    public int getActiveIndex() {
        return activeIndex;
    }

    public void setActiveIndex(int activeIndex) {
        this.activeIndex = activeIndex;
    }

}
