package cultivo;
import java.io.File;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

public class Inicio {
    public static void main(String[] args) throws Exception {
        Datos.preparar();
        Tomcat servidor = new Tomcat();
        servidor.setBaseDir(new File("runtime").getAbsolutePath());
        servidor.setPort(8080);
        servidor.getConnector().setProperty("address", "127.0.0.1");
        Context web = servidor.addWebapp("", new File("web").getAbsolutePath());
        web.setParentClassLoader(Inicio.class.getClassLoader());
        Tomcat.addServlet(web, "cultivo", new Controlador());
        web.addServletMappingDecoded("/panel", "cultivo");
        web.addServletMappingDecoded("/api/*", "cultivo");
        servidor.start();
        servidor.getServer().await();
    }
}
