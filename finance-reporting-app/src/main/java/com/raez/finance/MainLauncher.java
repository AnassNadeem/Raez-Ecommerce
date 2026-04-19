package com.raez.finance;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class MainLauncher {

    // IDE entry: classpath-only JavaFX triggers re-launch with module-path (Maven repo). Prefer: mvn javafx:run

    private static final String JAVAFX_VERSION = "21.0.2";
    private static final String[] JAVAFX_MODULES = {
        "javafx.base", "javafx.controls", "javafx.fxml", "javafx.graphics"
    };

    public static void main(String[] args) {
        if (isJavaFXOnModulePath()) {
            try {
                Class<?> app = Class.forName("javafx.application.Application");
                java.lang.reflect.Method launch = app.getMethod("launch", Class.class, String[].class);
                // Use Class.forName (not MainApp.class) so a mis-scoped IDE run classpath
                // does not emit "Unresolved compilation problem" stubs for MainApp.
                Class<?> mainApp = Class.forName("com.raez.finance.MainApp");
                launch.invoke(null, mainApp, args);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        } else {
            reLaunchWithJavaFX(args);
        }
    }

    private static boolean isJavaFXOnModulePath() {
        try {
            Class<?> applicationClass = Class.forName("javafx.application.Application");
            return applicationClass.getModule().isNamed();
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private static void reLaunchWithJavaFX(String[] args) {
        String javaHome  = System.getProperty("java.home");
        String javaBin   = javaHome + File.separator + "bin" + File.separator + "java";
        String classPath = System.getProperty("java.class.path");
        String userHome  = System.getProperty("user.home");
        Path   m2        = Paths.get(userHome, ".m2", "repository", "org", "openjfx");
        String os = System.getProperty("os.name", "").toLowerCase();
        String platform;
        if (os.contains("win")) {
            platform = "win";
        } else if (os.contains("mac")) {
            platform = "mac";
        } else {
            platform = "linux";
        }

        List<String> jfxJars = new ArrayList<>();
        for (String mod : JAVAFX_MODULES) {
            String artifact = mod.replace(".", "-");
            Path jar = m2.resolve(artifact)
                         .resolve(JAVAFX_VERSION)
                         .resolve(artifact + "-" + JAVAFX_VERSION + "-" + platform + ".jar");
            if (jar.toFile().exists()) jfxJars.add(jar.toAbsolutePath().toString());
        }

        if (jfxJars.isEmpty()) {
            System.err.println("[MainLauncher] JavaFX runtime jars not found in ~/.m2.");
            System.err.println("  -> Run: mvn javafx:run");
            System.err.println("  -> Or:  add --module-path <path>/lib --add-modules javafx.controls,javafx.fxml,javafx.graphics to your IDE VM args");
            System.exit(1);
        }

        List<String> cmd = new ArrayList<>();
        cmd.add(javaBin);
        cmd.add("--module-path");
        cmd.add(String.join(File.pathSeparator, jfxJars));
        cmd.add("--add-modules");
        cmd.add("javafx.controls,javafx.fxml,javafx.graphics");
        cmd.add("-cp");
        cmd.add(classPath);
        cmd.add("com.raez.finance.MainApp");
        for (String a : args) {
            cmd.add(a);
        }

        try {
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.inheritIO();
            Process p = pb.start();
            System.exit(p.waitFor());
        } catch (Exception e) {
            System.err.println("[MainLauncher] Re-launch failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}