import java.util.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;

public class LaunchOperationsTimeline {

    public List<LaunchPlan> readXML(String file) {
        List<LaunchPlan> list = new ArrayList<>();
        // TODO: Parse XML and populate launch plans
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new java.io.File(file));
            doc.getDocumentElement().normalize();
            NodeList planNodes = doc.getElementsByTagName("LaunchPlan");

            for (int i = 0; i < planNodes.getLength(); i++) {
                Element planElem = (Element) planNodes.item(i);
                String planName = planElem.getElementsByTagName("PlanName").item(0).getTextContent().trim();

                List<Operation> ops = new ArrayList<>();
                NodeList opNodes = planElem.getElementsByTagName("Operation");

                for (int j = 0; j < opNodes.getLength(); j++) {
                    Element opElem = (Element) opNodes.item(j);
                    int code = Integer.parseInt(opElem.getElementsByTagName("Code").item(0).getTextContent().trim());
                    String label = opElem.getElementsByTagName("Label").item(0).getTextContent().trim();
                    int time = Integer
                            .parseInt(opElem.getElementsByTagName("ExecutionTime").item(0).getTextContent().trim());
                    List<Integer> prereq = new ArrayList<>();
                    NodeList reqNodes = opElem.getElementsByTagName("RequiresOperation");
                    for (int k = 0; k < reqNodes.getLength(); k++) {
                        prereq.add(Integer.parseInt(reqNodes.item(k).getTextContent().trim()));
                    }

                    ops.add(new Operation(code, label, time, prereq));
                }

                list.add(new LaunchPlan(planName, ops));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }


    public void printTimeline(List<LaunchPlan> plans) {
        // TODO: Iterate and print each plan

        for (LaunchPlan plan : plans) {
            plan.print();
        }
    }
}