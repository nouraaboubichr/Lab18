import com.example.demo.ConfigView;
public class LocalCheck {
    public static void main(String[] args) {
        String synthetic="test-value-not-a-real-secret";
        var a=ConfigView.response("Bonjour depuis ConfigMap YAML!","staging",synthetic);
        if (a.toString().contains(synthetic) || !Boolean.TRUE.equals(a.get("databasePasswordConfigured"))) throw new AssertionError();
        System.out.println("PASS: configuration and secret presence (value hidden)");
        System.out.println(a);
        var b=ConfigView.response("Bonjour depuis fichier ConfigMap!","production",synthetic);
        if (!"production".equals(b.get("environment")) || b.toString().contains(synthetic)) throw new AssertionError();
        System.out.println("PASS: updated configuration without password exposure");
        System.out.println(b);
    }
}
