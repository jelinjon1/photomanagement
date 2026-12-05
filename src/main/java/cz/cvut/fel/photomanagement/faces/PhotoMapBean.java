/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cz.cvut.fel.photomanagement.faces;

import cz.cvut.fel.photomanagement.faces.util.MapPoint;
import cz.cvut.fel.photomanagement.services.PhotoDatabaseService;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import java.io.Serializable;
import java.util.List;
import java.util.logging.Logger;

/**
 *
 * @author jelinjon
 */
@Named(value = "photoMapBean")
@ViewScoped
public class PhotoMapBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private PhotoDatabaseService photoDatabaseService;

    private static final Logger log = Logger.getLogger(PhotoMapBean.class.getName());

    public PhotoMapBean() {
    }

    public String getPointsJson() {
//        List<MapPoint> pts = photoDatabaseService.findWithLocation().stream()
//                .map(p -> new MapPoint(p.getId(), p.getLatitude(), p.getLongitude(),
//                "documentfiles" + p.getPathToThumbail()))
//                .toList();

        List<MapPoint> pts = List.of(
                new MapPoint(1, 49.19, 16.60, null),
                new MapPoint(2, 49.19, 16.62, null),
                new MapPoint(3, 49.18, 16.63, null),
                new MapPoint(4, 49.18, 16.61, null),
                new MapPoint(5, 49.19, 16.60, null),
                new MapPoint(6, 49.18, 16.60, null),
                new MapPoint(7, 49.19, 16.61, null),
                new MapPoint(8, 49.19, 16.59, null),
                new MapPoint(9, 49.18, 16.61, null),
                new MapPoint(10, 49.18, 16.59, null)
        );

        Jsonb jsonb = JsonbBuilder.create();
        return jsonb.toJson(pts);
    }

}
