import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

public class RunTests {
    public static void main(String[] args) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(
                        DiscoverySelectors.selectClass("DepartmentTest"),
                        DiscoverySelectors.selectClass("LinkedListTest"),
                        DiscoverySelectors.selectClass("com.my.project.AssetTest"),
                        DiscoverySelectors.selectClass("com.my.project.ManReaderTest"),
                        DiscoverySelectors.selectClass("com.my.project.ManControllerTest"),
                        DiscoverySelectors.selectClass("com.my.project.AssetControllerTest"),
                        DiscoverySelectors.selectClass("com.my.project.RepositoryTest"),
                        DiscoverySelectors.selectClass("com.my.project.DatabaseLoaderTest"),
                        DiscoverySelectors.selectClass("com.my.project.MainStaticFunctionsTest")
                )
                .build();
        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        summary.printTo(new java.io.PrintWriter(System.out));
        for (TestExecutionSummary.Failure failure : summary.getFailures()) {
            System.out.println("FAILED: " + failure.getTestIdentifier().getDisplayName());
            failure.getException().printStackTrace(System.out);
        }
        if (summary.getTestsFailedCount() > 0) {
            System.exit(1);
        }
    }
}
