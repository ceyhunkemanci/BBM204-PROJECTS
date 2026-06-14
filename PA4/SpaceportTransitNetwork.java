import java.util.*;
import java.util.regex.*;

public class SpaceportTransitNetwork {

    double shuttleSpeed;
    final double walkSpeed = 1000 / 6.0;

    Station start, end;
    List<ShuttleCorridor> corridors;

    String content;

    int getInt(String v) {
        Pattern p = Pattern.compile(v + "\\s*=\\s*([-+]?[0-9]+)");
        Matcher m = p.matcher(content);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return 0;
    }

    double getDouble(String v) {
        // TODO: Regex for double
        Pattern p = Pattern.compile(v + "\\s*=\\s*([-+]?[0-9]*\\.?[0-9]+)");
        Matcher m = p.matcher(content);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        return 0.0;
    }

    Point getPoint(String v) {
        // TODO: Regex for point (x,y)
        Pattern p = Pattern.compile(v + "\\s*=\\s*\\(\\s*([-+]?[0-9]+)\\s*,\\s*([-+]?[0-9]+)\\s*\\)");
        Matcher m = p.matcher(content);
        if (m.find()) {
            return new Point(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)));
        }
        return null;
    }

    List<ShuttleCorridor> parseCorridors() {
        int numCorridors = getInt("num_shuttle_corridors");
        List<ShuttleCorridor> list = new ArrayList<>();
        // TODO: Parse corridor names and stations
        Pattern pName = Pattern.compile("corridor_name\\s*=\\s*\"([^\"]+)\"");
        Matcher mName = pName.matcher(content);
        Pattern pStat = Pattern.compile(
                "corridor_stations\\s*=\\s*((?:\\s*\\(\\s*[-+]?[0-9]+\\s*,\\s*[-+]?[0-9]+\\s*\\)\\s*)+)");
        Matcher mStat = pStat.matcher(content);

        while (mName.find() && mStat.find() && list.size() < numCorridors) {
            String name = mName.group(1);
            String statsStr = mStat.group(1);
            List<Station> stations = new ArrayList<>();
            Pattern pPoint = Pattern.compile("\\(\\s*([-+]?[0-9]+)\\s*,\\s*([-+]?[0-9]+)\\s*\\)");
            Matcher mPoint = pPoint.matcher(statsStr);
            int idx = 1;
            while (mPoint.find()) {
                int x = Integer.parseInt(mPoint.group(1));
                int y = Integer.parseInt(mPoint.group(2));
                stations.add(new Station(new Point(x, y), name + " Station " + idx++));
            }
            list.add(new ShuttleCorridor(name, stations));
        }
        return list;
    }

    void readInput(String f) {
        // TODO: Read file and initialize variables
        try {
            content = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(f)));
        } catch (Exception e) {
            e.printStackTrace();
        }
        shuttleSpeed = (getDouble("average_shuttle_speed") * 1000.0) / 60.0;
        start = new Station(getPoint("origin_point"), "Origin Point");
        end = new Station(getPoint("destination_point"), "Destination Point");
        corridors = parseCorridors();
    }

}