package templatesTutorial;

import java.beans.XMLDecoder;
import java.io.*;
import java.util.List;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;

public class PrintInvitations {
    public static void main(String[] args) {
        try {
            System.out.println("Starting to generate invitations...");

            // 1. Read XML data
            List<Person> people = readPeopleFromXML("friends.xml");
            System.out.println("Successfully read data for " + people.size() + " people");

            // 2. Initialize Velocity engine
            VelocityEngine velocityEngine = new VelocityEngine();
            velocityEngine.init();

            // 3. Create output file
            FileWriter writer = new FileWriter("invitations.txt");

            // 4. Generate invitation for each person
            for (Person person : people) {
                System.out.println("Generating invitation for " + person.getFirstName() + " " + person.getName());

                VelocityContext context = new VelocityContext();
                context.put("person", person);
                context.put("address", person.getAddress()); // 添加地址对象

                String templateString = buildTemplateString(person);

                StringWriter sw = new StringWriter();
                velocityEngine.evaluate(context, sw, "InvitationTemplate", templateString);

                writer.write(sw.toString());
                writer.write("---\n\n"); // Separator
            }

            writer.close();
            System.out.println("✅ Invitations successfully generated to invitations.txt file");

        } catch (Exception e) {
            System.err.println("❌ Error generating invitations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static List<Person> readPeopleFromXML(String filename) throws FileNotFoundException {
        System.out.println("Reading XML file: " + filename);
        try (XMLDecoder decoder = new XMLDecoder(new BufferedInputStream(new FileInputStream(filename)))) {
            @SuppressWarnings("unchecked")
            List<Person> people = (List<Person>) decoder.readObject();
            return people;
        } catch (Exception e) {
            throw new RuntimeException("Error reading XML file: " + filename, e);
        }
    }

    private static String buildTemplateString(Person person) {

        String salutation = person.getGender() == Gender.FEMALE ? "Ms." : "Mr.";

        return "To\n" +
                salutation + " " + person.getFirstName() + " " + person.getName() + "\n" +
                person.getAddress().getNumber() + " " + person.getAddress().getStreet() + "\n" +
                person.getAddress().getTown() + "\n\n" +
                "Dear " + person.getFirstName() + ",\n\n" +
                "I would like to invite you to a party this Saturday, 8PM at my place.\n\n" +
                "Cheers, me\n\n";
    }
}