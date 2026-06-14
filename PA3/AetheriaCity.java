import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.io.File;

/**
 * AetheriaCity – Main entry point.
 *
 * Parse AetheriaCity.xml, build the required graphs, and call your
 * implementations in sequence.
 *
 * Usage:
 * javac *.java -d .
 * java AetheriaCity <AetheriaCity>
 */
public class AetheriaCity {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("Usage: java AetheriaCity <xml-file>");
            return;
        }
        Document document = parseXML(args[0]);
        printBanner("AETHERIA CITY \u2013 Full System Boot Report");

        // TODO: Parse <districts>, build Graph, call PowerGrid
        printBanner("PART A  |  Power Grid");
        NodeList dNodes = document.getElementsByTagName("district");
        int vertexC = dNodes.getLength();
        String[] districtNames = new String[vertexC];
        int index = 0;
        while (index < vertexC) {
            Element elem = (Element) dNodes.item(index);
            String rawIdent = getText(elem, "id");
            districtNames[Integer.parseInt(rawIdent.substring(1))] = getText(elem, "name");
            index++;
        }

        Graph pGraph = new Graph(vertexC);
        int jndex = 0;
        while (jndex < vertexC) {
            Element elem = (Element) dNodes.item(jndex);
            int origin = Integer.parseInt(getText(elem, "id").substring(1));
            NodeList connectionNodes = elem.getElementsByTagName("link");
            for (int k = 0; k < connectionNodes.getLength(); k++) {
                Element connection = (Element) connectionNodes.item(k);
                int dest = Integer.parseInt(getText(connection, "target").substring(1));
                if (origin < dest) {
                    pGraph.addEdge(new Edge(origin, dest, Double.parseDouble(getText(connection, "cableCost"))));
                }
            }
            jndex++;
        }

        boolean isAllConnected = PowerGrid.isConnected(pGraph);
        System.out.println("City fully connected? " + (isAllConnected ? "YES" : "NO"));
        System.out.println();

        java.util.List<Edge> minimumTree = PowerGrid.kruskalMST(pGraph);
        System.out.println("Minimum Spanning Tree (" + minimumTree.size() + " cables):");
        double sumCost = 0.0;
        for (Edge edge : minimumTree) {
            int nodeV = edge.either();
            int nodeW = edge.other(nodeV);
            sumCost += edge.weight();
            System.out.printf("  %-22s ↔ %-22s cost: %.0f%n", districtNames[nodeV], districtNames[nodeW],
                    edge.weight());
        }
        System.out.printf("Total minimum cable cost: %.0f units%n", sumCost);

        // TODO: Parse <bootDependencies>, build Digraph, call BootSequence
        printBanner("PART B  |  Master Boot Sequence (valid order)");
        NodeList systemNodes = document.getElementsByTagName("s");
        int totalSystems = systemNodes.getLength();
        String[] systemNames = new String[totalSystems];
        for (int m = 0; m < totalSystems; m++) {
            Element sElement = (Element) systemNodes.item(m);
            systemNames[Integer.parseInt(getText(sElement, "id").substring(1))] = getText(sElement, "name");
        }

        Digraph bGraph = new Digraph(totalSystems);
        for (int m = 0; m < totalSystems; m++) {
            Element sElement = (Element) systemNodes.item(m);
            int sysId = Integer.parseInt(getText(sElement, "id").substring(1));
            NodeList reqs = sElement.getElementsByTagName("req");
            int reqIdx = 0;
            while (reqIdx < reqs.getLength()) {
                int rId = Integer.parseInt(reqs.item(reqIdx).getTextContent().trim().substring(1));
                bGraph.addEdge(rId, sysId);
                reqIdx++;
            }
        }
        BootSequence.computeBootSequence(bGraph, systemNames);

        System.out.println("--- Introducing circular dependency (deadlock demo) ---");
        Digraph cycleGraph = new Digraph(totalSystems);
        for (int m = 0; m < totalSystems; m++) {
            Element sElement = (Element) systemNodes.item(m);
            int sysId = Integer.parseInt(getText(sElement, "id").substring(1));
            NodeList reqs = sElement.getElementsByTagName("req");
            for (int p = 0; p < reqs.getLength(); p++) {
                cycleGraph.addEdge(Integer.parseInt(reqs.item(p).getTextContent().trim().substring(1)), sysId);
            }
        }
        cycleGraph.addEdge(1, 0);
        BootSequence.computeBootSequence(cycleGraph, systemNames);
        // TODO: Parse <fiberLinks>, build Digraph, call CommHubs
        printBanner("PART C  |  Secure Communication Hubs (SCCs)");
        NodeList stNodes = document.getElementsByTagName("station");
        int stCount = stNodes.getLength();
        String[] stNames = new String[stCount];
        for (int x = 0; x < stCount; x++) {
            Element stationElem = (Element) stNodes.item(x);
            stNames[Integer.parseInt(getText(stationElem, "id").substring(1))] = getText(stationElem, "name");
        }

        Digraph fGraph = new Digraph(stCount);
        for (int x = 0; x < stCount; x++) {
            Element stationElem = (Element) stNodes.item(x);
            int stId = Integer.parseInt(getText(stationElem, "id").substring(1));
            NodeList outboundLinks = stationElem.getElementsByTagName("link");
            for (int y = 0; y < outboundLinks.getLength(); y++) {
                fGraph.addEdge(stId, Integer.parseInt(getText((Element) outboundLinks.item(y), "target").substring(1)));
            }
        }
        CommHubs.findHighInteractionZones(fGraph, stNames);
        // TODO: Parse <leakScenarios>, call BioLeakContainment
        printBanner("PART D  |  Bio-Leak Containment Protocol");
        NodeList scNodes = document.getElementsByTagName("scenario");
        for (int z = 0; z < scNodes.getLength(); z++) {
            int srcId = Integer.parseInt(getText((Element) scNodes.item(z), "sourceId").substring(1));
            System.out.println("Leak origin: " + stNames[srcId] + " (id=" + srcId + ")\n");
            BioLeakContainment.dfsReachable(fGraph, srcId, stNames);
            BioLeakContainment.bfsLayers(fGraph, srcId, stNames);
        }
    }
    // ── XML helpers ──────────────────────────────────────────────────

    private static Document parseXML(String filename) throws Exception {
        File file = new File(filename + ".xml");
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(file);
        doc.getDocumentElement().normalize();
        return doc;
    }

    private static String getText(Element parent, String tag) {
        NodeList nl = parent.getElementsByTagName(tag);
        if (nl.getLength() == 0)
            return "";
        return nl.item(0).getTextContent().trim();
    }

    static void printBanner(String title) {
        String line = "═".repeat(60);
        System.out.println("\n" + line);
        System.out.println("  " + title);
        System.out.println(line);
    }
}
