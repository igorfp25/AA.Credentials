package commands;

import com.automation.commands.GeneratePasswordCommand;
import com.automationanywhere.botcommand.data.Value;
import com.automationanywhere.botcommand.data.impl.BooleanValue;
import com.automationanywhere.botcommand.data.impl.CredentialObject;
import com.automationanywhere.botcommand.data.impl.NumberValue;
import com.automationanywhere.botcommand.data.impl.StringValue;
import com.automationanywhere.botcommand.exception.BotCommandException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Runs the command the way a bot does: fills in the form described by the generated
 * package.json and calls the generated command class.
 */
public class Test_Package {

    private Map<String, Value> form;

    @BeforeMethod
    public void fillInForm() throws Exception {

        form = new HashMap<>();

        try (InputStream packageJson = getClass().getResourceAsStream("/package.json")) {

            JsonNode command = new ObjectMapper().readTree(packageJson).get("commands").get(0);

            for (JsonNode field : command.get("attributes")) {
                form.put(field.get("name").asText(), valueFor(field.get("type").asText()));
            }
        }
    }

    @Test
    public void shouldGeneratePasswordFromPackagedForm() {

        Optional<Value> result = new GeneratePasswordCommand().execute(null, form, new HashMap<>());

        String password = ((CredentialObject) result.get()).get().getInsecureString();

        Assert.assertEquals(password.length(), 12);
    }

    @Test(expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = "Field 'useNumbers' must not be null\\.")
    public void shouldNameTheMissingOption() {

        form.remove("useNumbers");

        new GeneratePasswordCommand().execute(null, form, new HashMap<>());
    }

    private static Value valueFor(String type) {

        switch (type) {
            case "NUMBER":
                return new NumberValue(12.0);
            case "BOOLEAN":
                return new BooleanValue(true);
            default:
                return new StringValue("");
        }
    }
}
