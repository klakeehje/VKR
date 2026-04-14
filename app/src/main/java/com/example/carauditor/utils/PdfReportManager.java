package com.example.carauditor.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import com.example.carauditor.R;
import com.example.carauditor.models.AuctionSheet;
import java.util.HashMap;
import java.util.Map;

public class PdfReportManager {

    private static final Map<String, Rect> partCoordinates = new HashMap<>();

    static {
        // Координаты для меток на схеме
        partCoordinates.put("FRONT_BUMPER", new Rect(250, 180, 350, 200));
        partCoordinates.put("HOOD", new Rect(250, 230, 350, 280));
        partCoordinates.put("ROOF", new Rect(250, 330, 350, 400));
        partCoordinates.put("TRUNK", new Rect(250, 460, 350, 500));
        partCoordinates.put("REAR_BUMPER", new Rect(250, 510, 350, 530));
        
        partCoordinates.put("FRONT_FENDER_LEFT", new Rect(150, 220, 200, 260));
        partCoordinates.put("DOOR_FRONT_LEFT", new Rect(150, 280, 200, 350));
        partCoordinates.put("DOOR_REAR_LEFT", new Rect(150, 370, 200, 440));
        partCoordinates.put("QUARTER_PANEL_LEFT", new Rect(150, 460, 200, 500));
        
        partCoordinates.put("FRONT_FENDER_RIGHT", new Rect(400, 220, 450, 260));
        partCoordinates.put("DOOR_FRONT_RIGHT", new Rect(400, 280, 450, 350));
        partCoordinates.put("DOOR_REAR_RIGHT", new Rect(400, 370, 450, 440));
        partCoordinates.put("QUARTER_PANEL_RIGHT", new Rect(400, 460, 450, 500));
    }

    public static void drawCarDiagram(Canvas canvas, Context context, AuctionSheet sheet) {
        Paint paint = new Paint();
        
        // ЗАГРУЗКА PNG КАРТИНКИ
        Bitmap carBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.car_diagram);
        if (carBitmap != null) {
            Rect destRect = new Rect(100, 160, 500, 540);
            canvas.drawBitmap(carBitmap, null, destRect, paint);
        }

        paint.setColor(Color.RED);
        paint.setTextSize(12f);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        for (Map.Entry<String, String> entry : sheet.getExteriorGrades().entrySet()) {
            String gradesStr = entry.getValue();
            if (gradesStr == null || gradesStr.equals("---")) continue;

            Rect pos = partCoordinates.get(entry.getKey());
            if (pos != null) {
                String[] codes = gradesStr.split(" ");
                float currentY = (float) pos.top;
                for (String code : codes) {
                    canvas.drawText(code, (float)pos.left, currentY, paint);
                    currentY += 14f;
                }
            }
        }
    }

    public static String getPartDisplayName(String p) {
        switch(p) {
            case "FRONT_FENDER_LEFT": return "Лев. перед. крыло"; 
            case "DOOR_FRONT_LEFT": return "Лев. перед. дверь"; 
            case "DOOR_REAR_LEFT": return "Лев. зад. дверь";
            case "QUARTER_PANEL_LEFT": return "Лев. зад. арка"; 
            case "FRONT_FENDER_RIGHT": return "Прав. перед. крыло"; 
            case "DOOR_FRONT_RIGHT": return "Прав. перед. дверь";
            case "DOOR_REAR_RIGHT": return "Прав. зад. дверь"; 
            case "QUARTER_PANEL_RIGHT": return "Прав. зад. арка"; 
            case "REAR_BUMPER": return "Задний бампер";
            case "HOOD": return "Капот"; 
            case "ROOF": return "Крыша"; 
            case "TRUNK": return "Багажник"; 
            case "FRONT_BUMPER": return "Передний бампер"; 
            default: return p;
        }
    }
}
