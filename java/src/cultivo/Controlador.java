package cultivo;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.SQLException;
import java.util.*;
import com.fasterxml.jackson.databind.*;

public class Controlador extends HttpServlet {
    private final ObjectMapper json=new ObjectMapper();
    private boolean api(HttpServletRequest r){return r.getServletPath().equals("/api");}
    private String recurso(HttpServletRequest r){return Optional.ofNullable(r.getPathInfo()).orElse("").replaceFirst("^/","");}
    private void enviar(HttpServletResponse s,int estado,Object valor)throws IOException{
        s.setStatus(estado);s.setContentType("application/json;charset=UTF-8");json.writeValue(s.getWriter(),valor);
    }
    private void panel(HttpServletRequest r,HttpServletResponse s)throws IOException,ServletException,SQLException{
        for(String nombre:List.of("estacas","mediciones","alertas")) r.setAttribute(nombre,Datos.listar(nombre));
        r.getRequestDispatcher("/WEB-INF/panel.jsp").forward(r,s);
    }
    protected void doGet(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException{
        try{
            if(!api(r)){panel(r,s);return;}
            if(!List.of("estacas","mediciones","alertas").contains(recurso(r))){enviar(s,404,Map.of("mensaje","Ruta desconocida."));return;}
            enviar(s,200,Datos.listar(recurso(r)));
        }catch(SQLException e){throw new ServletException(e);}
    }
    protected void doPost(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException{
        r.setCharacterEncoding("UTF-8");
        int estado=201;String mensaje;
        try {
            String destino=api(r)?recurso(r):r.getParameter("recurso");
            if(!"estacas".equals(destino)&&!"mediciones".equals(destino)){enviar(s,404,Map.of("mensaje","Ruta de escritura desconocida."));return;}
            JsonNode entrada;
            if(api(r)){
                if(r.getContentType()==null || !r.getContentType().split(";")[0].equalsIgnoreCase("application/json")){enviar(s,415,Map.of("mensaje","Se requiere application/json."));return;}
                entrada=json.readTree(r.getInputStream());
                if(entrada==null||!entrada.isObject())throw new IllegalArgumentException("Se esperaba un objeto JSON.");
            }else{
                var campos=json.createObjectNode();
                r.getParameterMap().forEach((k,v)->campos.put(k,v[0]));entrada=campos;
            }
            mensaje=Datos.guardar(destino,entrada);
        }catch(com.fasterxml.jackson.core.JsonProcessingException e){estado=400;mensaje="JSON inválido.";}
        catch(IllegalArgumentException e){estado=400;mensaje=e.getMessage();}
        catch(SQLException e){
            if("23505".equals(e.getSQLState())){estado=409;mensaje="El código ya está registrado.";}
            else if("23506".equals(e.getSQLState())){estado=422;mensaje="La estaca indicada no existe.";}
            else throw new ServletException(e);
        }
        if(api(r)){enviar(s,estado,Map.of("mensaje",mensaje));return;}
        if(estado==201){s.sendRedirect(r.getContextPath()+"/panel?guardado=1");return;}
        r.setAttribute("error",mensaje);s.setStatus(estado);
        try{panel(r,s);}catch(SQLException e){throw new ServletException(e);}
    }
}
