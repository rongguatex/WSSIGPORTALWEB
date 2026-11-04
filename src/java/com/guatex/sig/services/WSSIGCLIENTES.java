package com.guatex.sig.services;

import com.guatex.sig.controllers.C_GuiasMasivas;
import com.guatex.sig.controllers.EliminacionControler;
import com.guatex.sig.controllers.ModificarGuiaController;
import com.guatex.sig.datos.D_Clientes;
import com.guatex.sig.datos.D_Detalle;
import com.guatex.sig.datos.D_FacCliente;
import com.guatex.sig.datos.D_Facusuarios;
import com.guatex.sig.datos.D_Guia;
import com.guatex.sig.datos.D_ImpresionSIG;
import com.guatex.sig.datos.D_UsuarioOpcion;
import com.guatex.sig.entidades.EWSSIGCLIENTES;
import com.guatex.sig.entidades.E_Cliente;
import com.guatex.sig.entidades.E_Credenciales;
import com.guatex.sig.entidades.E_Departamento;
import com.guatex.sig.entidades.E_FacCliente;
import com.guatex.sig.entidades.E_Facusuario;
import com.guatex.sig.entidades.E_Guia;
import com.guatex.sig.entidades.E_ImpresionSIG;
import com.guatex.sig.entidades.E_JUsuarioOpcion;
import com.guatex.sig.entidades.E_Municipio;
import com.guatex.sig.entidades.E_PuntoCobertura;
import com.guatex.sig.entidades.E_Servicio;
import com.guatex.sig.entidades.E_Solicitud;
import com.guatex.sig.entidades.E_respuestaClientes;
import com.guatex.sig.entidades.RespuestaGeneral;
import com.guatex.sig.entidadesRespuesta.E_RespuestaDetalle;
import com.guatex.sig.entidadesRespuesta.E_RespuestaGuia;
import com.guatex.sig.utils.ConvertidorXML;
import com.guatex.sig.utils.ParseadorXML;
import com.guatex.sig.utils.Utils;
import com.guatex.sig.utils.ValidacionCredenciales;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.jws.WebService;
import javax.jws.WebMethod;
import javax.jws.WebParam;

@WebService(serviceName = "WSSIGCLIENTES")
public class WSSIGCLIENTES {

    /**
     * Método para búsqueda de cliente por código.
     *
     * @param xml
     * @return
     */
    @WebMethod(operationName = "busquedaCliente")
    public String busquedaCliente(@WebParam(name = "datos") String xml) {
        System.out.println("xml: \n"+xml);
        EWSSIGCLIENTES datos = (EWSSIGCLIENTES) new ParseadorXML().parseoXML(xml, EWSSIGCLIENTES.class);
        if (datos.getCredenciales() == null) {
            return new ConvertidorXML().RespuestaGeneralSIG("500", "Error en el envío de datos, por favor, intente de nuevo.");
        }

        E_FacCliente paramsUsuario = new D_FacCliente().obtenerParamsUsuario(datos.getCredenciales());
        if (paramsUsuario == null) {
            return new ConvertidorXML().RespuestaGeneralSIG("500", "Usuario inválido, por favor, intente de nuevo.");
        }

        E_respuestaClientes respuesta = new D_Clientes().ObtenerCliente(paramsUsuario, datos.getCredenciales());
        return new ConvertidorXML().respuestaXMLDatosCliente(respuesta).replaceAll("&", "&amp;");
    }

    /**
     * Método para búsqueda de cliente por algún parámetro (nombre, telefono,
     * códgio, ect..).
     *
     * @param xml
     * @return
     */
    @WebMethod(operationName = "busquedaClientes")
    public String busquedaClientes(@WebParam(name = "datos") String xml) {
        EWSSIGCLIENTES<E_Cliente> datos = (EWSSIGCLIENTES<E_Cliente>) new ParseadorXML().parseoXML(xml, EWSSIGCLIENTES.class, E_Cliente.class);
        if (datos.getCredenciales() == null || datos.getDatosEntrada() == null) {
            return new ConvertidorXML().RespuestaGeneralSIG("500", "Error en el envío de datos, por favor, intente de nuevo.");
        }

        E_FacCliente paramsUsuario = new D_FacCliente().obtenerParamsUsuario(datos.getCredenciales());
        if (paramsUsuario == null) {
            return new ConvertidorXML().RespuestaGeneralSIG("500", "Usuario inválido, por favor, intente de nuevo.");
        }

        E_respuestaClientes respuesta = new D_Clientes().ObtenerListadoClientes(paramsUsuario, datos);
        return new ConvertidorXML().respuestaXMLDatosCliente(respuesta).replaceAll("&", "&amp;");
    }

    /**
     * Método para listar todos los clientes.
     *
     * @param xml
     * @return
     */
    @WebMethod(operationName = "busquedaTodosClientes")
    public String busquedaTodosClientes(@WebParam(name = "datos") String xml) {

        EWSSIGCLIENTES<E_Cliente> datos = (EWSSIGCLIENTES<E_Cliente>) new ParseadorXML().parseoXML(xml, EWSSIGCLIENTES.class, E_Cliente.class);
        if (datos.getCredenciales() == null) {
            return new ConvertidorXML().RespuestaGeneralSIG("500", "Error en el envío de datos, por favor, intente de nuevo.");
        }

        E_FacCliente paramsUsuario = new D_FacCliente().obtenerParamsUsuario(datos.getCredenciales());
        if (paramsUsuario == null) {
            return new ConvertidorXML().RespuestaGeneralSIG("500", "Usuario inválido, por favor, intente de nuevo.");
        }

        E_respuestaClientes resp = new D_Clientes().ObtenerTodosClientes(paramsUsuario, datos.getCredenciales());

        if (resp == null) {
            return new ConvertidorXML().RespuestaGeneralSIG("500", "Error en la consulta de datos.");
        }

        return "<WSSIGCLIENTES>"
                + new ParseadorXML().parseoObj(resp, E_respuestaClientes.class).replaceAll("&", "&amp;")
                + "</WSSIGCLIENTES>";
    }

    /**
     * busqueda de listado de guias por rango de fechas, tipo de impresión que
     * no hayan sido recolectadas.
     *
     * Tipos de impresión: S = impresa, G = guardada.
     *
     * @param datos
     * @return
     */
    @WebMethod(operationName = "busquedaGuiasxTipoImpresion")
    public String busquedaGuiasxTipoImpresion(@WebParam(name = "datos") String datos) {
        E_Guia datosSolicitud = new ConvertidorXML().solicitudGuiasSinImprimir(datos);
        if (!datosSolicitud.getFECHA_INICIAL().isEmpty()
                && !datosSolicitud.getFECHA_FINAL().isEmpty()
                && !datosSolicitud.getCODCOB().isEmpty()
                && !datosSolicitud.getIMPRESO().isEmpty()) {
            E_RespuestaGuia respuesta = new D_Guia().BuscarRangoFechaJGuiasNoImpresas(datosSolicitud);
            return new ConvertidorXML()
                    .respuestaXMLDatosGuia(respuesta, new E_Departamento(), new E_Municipio(), new E_PuntoCobertura())
                    .replaceAll("&", "&amp;");
        } else {
            return new ConvertidorXML().BadRequest();
        }
    }

    /**
     * Método para obtener el detalle de guías y mostrarlo en la tabla de datos
     * de guía.
     *
     * @param noguia
     * @return
     */
    @WebMethod(operationName = "obtenerDetalleGuia")
    public String obtenerDetalleGuia(@WebParam(name = "datos") String noguia) {
        noguia = noguia == null ? "" : noguia.trim();
        if (!noguia.isEmpty()) {
            E_RespuestaDetalle respuesta = new D_Detalle().buscarDetalleGuia(noguia);
            return new ConvertidorXML().respuestaXMLDetalleGuia(respuesta).replaceAll("&", "&amp;");
        } else {
            return new ConvertidorXML().BadRequest();
        }
    }

    /**
     * Método para realizar el insert en la tabla SIG_IMPRESION en la pantalla
     * de guias sin imprimir.
     *
     * @param XML
     * @return
     */
    @WebMethod(operationName = "insertarImpresionData")
    public String insertarImpresionData(@WebParam(name = "datos") String XML) {
        System.out.println("insertarImpresionData xml: ");
        System.out.println(XML);
        List<E_ImpresionSIG> impresiones = new ConvertidorXML().getObjectImpresion(XML);
        return new D_ImpresionSIG().insertaImpresionSIG(impresiones).replaceAll("&", "&amp;");
    }

    /**
     * Método para realizar el insert en la tabla SIG_IMPRESION en la pantalla
     * de reimpresión de guías.
     *
     * @param XML
     * @return
     */
    @WebMethod(operationName = "insertaReimpresion")
    public String insertaReimpresion(@WebParam(name = "datos") String XML) {
        System.out.println("Inserta reimpresión xml: ");
        System.out.println(XML);
        List<E_ImpresionSIG> impresiones = new ConvertidorXML().getObjectImpresion(XML);
        return new D_ImpresionSIG().insertaReimpresion(impresiones).replaceAll("&", "&amp;");
    }

    /**
     * Busca los datos de una guía que no haya sido impresa y tampoco entregada.
     *
     * @param XML
     * @return - xml con datos de la guía encontrada, en caso de error xml con
     * código de respuesta 400
     */
    @WebMethod(operationName = "obtenerDatosxGuiaNoImpresa")
    public String obtenerDatosxGuiaNoImpresa(@WebParam(name = "datos") String XML) {
        if (!(XML == null ? "" : XML.trim()).isEmpty()) {
            return new ModificarGuiaController().obtenerDatosGuia(XML).replaceAll("&", "&amp;");
        }
        return new ConvertidorXML().BadRequest();
    }

    /**
     * Método para validar y generar guías masivas.
     * @param XML
     * @return 
     */
    @WebMethod(operationName = "creacionGuiasMasivas")
    public String creacionGuiasMasivas(@WebParam(name = "datos") String XML) {
        if (!(XML == null ? "" : XML.trim()).isEmpty()) {
            return new C_GuiasMasivas().creacionGuiasMasivas(XML.trim()).replaceAll("&", "&amp;");
        }
        return new ConvertidorXML().BadRequest();
    }

    /**
     * Método no implementado.
     *
     * @param XML
     * @return
     */
    @WebMethod(operationName = "modificaGuia")
    public String modificaGuia(@WebParam(name = "datos") String XML) {
        if (!(XML == null ? "" : XML.trim()).isEmpty()) {
            return new ModificarGuiaController().modificaGuia(XML.trim()).replaceAll("&", "&amp;");
        }
        return new ConvertidorXML().BadRequest();
    }

    /**
     * Método para obtener las opciones del usuario que se han configurado en el
     * portal corporativo.
     *
     * @param XML
     * @return
     */
    @WebMethod(operationName = "obtenerOpciones")
    public String obtenerOpciones(@WebParam(name = "datos") String XML) {
        if (!(XML == null ? "" : XML.trim()).isEmpty()) {
            EWSSIGCLIENTES<?> parseoXML = (EWSSIGCLIENTES<?>) new ParseadorXML().parseoXML(XML, EWSSIGCLIENTES.class);

            if (parseoXML.getCredenciales() == null) {
                return new ConvertidorXML().BadRequest();
            }

            if (new ValidacionCredenciales().validar(parseoXML.getCredenciales()).getCodigo().equals("0000")) {
                List<E_JUsuarioOpcion> opciones = new D_UsuarioOpcion().obtenerOpciones(parseoXML.getCredenciales().getUsuarioCompuesto());
                if (opciones == null) {
                    return new ConvertidorXML().InternalServerError();
                }

                if (!opciones.isEmpty()) {
                    RespuestaGeneral respuesta = new RespuestaGeneral("200", "OK");

                    String respuestaXML = new ParseadorXML().parseoObj(respuesta, RespuestaGeneral.class);

                    StringBuilder opcionesXML = new StringBuilder("<OPCIONES>");
                    for (E_JUsuarioOpcion opcion : opciones) {
                        opcionesXML.append(new ParseadorXML().parseoObj(opcion, E_JUsuarioOpcion.class));
                    }
                    opcionesXML.append("</OPCIONES>");
                    return "<WSSIGCLIENTES>" + respuestaXML + opcionesXML.toString() + "</WSSIGCLIENTES>";
                } else {
                    return new ConvertidorXML().NoContent();
                }
            }
        }
        return new ConvertidorXML().BadRequest();
    }

    /**
     * Método para obtener la URL de descarga de rotulador a través del id de
     * servicio.
     *
     * @param XML
     * @return
     */
    @WebMethod(operationName = "descargaRotulador")
    public String descargaRotulador(@WebParam(name = "datos") String XML) {
        if (!(XML == null ? "" : XML.trim()).isEmpty()) {
            EWSSIGCLIENTES<E_Solicitud> parseoXML = (EWSSIGCLIENTES<E_Solicitud>) new ParseadorXML().parseoXML(XML, EWSSIGCLIENTES.class, E_Solicitud.class);

            if (parseoXML.getCredenciales() == null || parseoXML.getDatosEntrada().getListadoGuiaImpresion() == null) {
                return new ConvertidorXML().BadRequest();
            }

            if (new ValidacionCredenciales().validar(parseoXML.getCredenciales()).getCodigo().equals("0000")) {
                List<E_ImpresionSIG> datos = parseoXML.getDatosEntrada().getListadoGuiaImpresion();
                if (!datos.isEmpty()) {
                    String respuesta = "";

                    if (parseoXML.getCredenciales().getTipo().equalsIgnoreCase("S")) {
                        respuesta = new D_Guia().validaImpresion(datos);

                        if (respuesta.equals("998")) { //verifica si la guía ha sido impresa anteriormente
                            return "<WSSIGCLIENTES>" + new ConvertidorXML().isPrinted() + "</WSSIGCLIENTES>";
                        }
                    }

                    if (parseoXML.getCredenciales().getTipo().equalsIgnoreCase("R")) { //reimpresión de guías
                        respuesta = new D_Guia().validaRecoleccion(datos);

                        if (respuesta.equals("999")) { //verifica si la guía ha sido entregada anteriormente
                            return "<WSSIGCLIENTES>" + new ConvertidorXML().IsDerivered() + "</WSSIGCLIENTES>";
                        }
                    }

                    List<E_Servicio> serviciosId = new D_Guia().obtenerIdServicio(datos);

                    if (serviciosId == null || serviciosId.size() != datos.size()) {
                        return new ConvertidorXML().InternalServerError();
                    }

                    String respuestaXML = new ParseadorXML().parseoObj(new RespuestaGeneral("200", "OK"), RespuestaGeneral.class);
                    StringBuilder servicioXML = new StringBuilder("<SERVICIOS>");

                    for (E_Servicio servicio : serviciosId) {
                        servicio.setURLSERVICIO("https://sig.guatex.gt/WSPGimpresion/GeneraPDF?idservicio=" + servicio.getIDSERVICIO());
                        //servicio.setURLSERVICIO("http://192.168.11.178:8080/WSPGimpresion/GeneraPDF?idservicio=" + servicio.getIDSERVICIO());
                        servicioXML.append(new ParseadorXML().parseoObj(servicio, E_Servicio.class));
                    }

                    servicioXML.append("</SERVICIOS>");

                    return "<WSSIGCLIENTES>" + respuestaXML + servicioXML.toString() + "</WSSIGCLIENTES>";
                }
            }
            return new ConvertidorXML().Unauthorized();
        }
        return new ConvertidorXML().BadRequest();
    }

    /**
     * Método para obtener el listado de guías a eliminar por el usuario según
     * su UEGUIAS.
     *
     * @param XML
     * @return
     */
    @WebMethod(operationName = "obtenerGuiasAEliminar")
    public String obtenerGuiasAEliminar(@WebParam(name = "datos") String XML) {
        if (!(XML == null ? "" : XML.trim()).isEmpty()) {
            XML = XML.replace("&", "&amp;");
            XML = XML.replace("\"", "&quot;");
            XML = XML.replace("\'", "&apos;");
            EWSSIGCLIENTES<?> parseoXML = (EWSSIGCLIENTES<?>) new ParseadorXML().parseoXML(XML, EWSSIGCLIENTES.class);

            if (parseoXML.getCredenciales() != null) {
                E_Credenciales credenciales = parseoXML.getCredenciales();
                E_Facusuario datosUsuario = new D_Facusuarios().obtenerDatosUsuario(credenciales.getUsuarioCompuesto());

                if (datosUsuario == null || datosUsuario.getUEGUIAS().isEmpty() || datosUsuario.getPADRE().isEmpty()) {
                    Logger.getLogger(WSSIGCLIENTES.class.getName()).log(Level.SEVERE, "Error al obtener datos del usuario.");
                    return "<WSSIGCLIENTES>"
                            + new ParseadorXML().parseoObj(
                                    new RespuestaGeneral("9999", "Ocurrió un error al obtener datos del usuario."),
                                    RespuestaGeneral.class)
                            + "</WSSIGCLIENTES>";
                }

                E_RespuestaGuia resultado = new D_Guia().obtenerGuiasEliminar(credenciales, datosUsuario);

                if (!resultado.getCODIGO().equals("200")) {
                    return "<WSSIGCLIENTES>"
                            + new ParseadorXML().parseoObj(
                                    new RespuestaGeneral("9998", resultado.getMENSAJE()),
                                    RespuestaGeneral.class)
                            + "</WSSIGCLIENTES>";
                }

                return "<WSSIGCLIENTES>"
                        + new ParseadorXML().parseoObj(resultado, E_RespuestaGuia.class).replaceAll("&", "&amp;")
                        + "</WSSIGCLIENTES>";
            }
        }

        Logger.getLogger(WSSIGCLIENTES.class.getName()).log(Level.SEVERE, "Error en el envío de datos al ws.");
        return "<WSSIGCLIENTES>"
                + new ParseadorXML().parseoObj(
                        new RespuestaGeneral("9999", "Error en el envío de datos, por favor, intente de nuevo."),
                        RespuestaGeneral.class)
                + "</WSSIGCLIENTES>";
    }

    /**
     * Método que realiza la eliminación de guías multiples.
     *
     * @param XML
     * @return
     */
    @WebMethod(operationName = "eliminacionMultiple")
    public String eliminacionMultiple(@WebParam(name = "datos") String XML) {
        System.out.println("eliminacionMultiple xml:");
        System.out.println(XML);
        if (Utils.quitaNulo(XML).isEmpty()) {
            Logger.getLogger(WSSIGCLIENTES.class.getName()).log(Level.SEVERE, "Error en el envío de datos al ws.");
            return new ConvertidorXML().RespuestaGeneralSIG("500", "Error en el envío de datos, por favor, intente de nuevo");
        }

        XML = Utils.codificaCaracteres(XML);
        return new EliminacionControler().EliminacionDeGuias(XML);
    }
    
//    @WebMethod(operationName = "eliminacionMultiple")
//    public String eliminacionMultiple(@WebParam(name = "datos") String XML) {
//        System.out.println("eliminacionMultiple xml:");
//        System.out.println(XML);
//        if (Utils.quitaNulo(XML).isEmpty()) {
//            Logger.getLogger(WSSIGCLIENTES.class.getName()).log(Level.SEVERE, "Error en el envío de datos al ws.");
//            return new ConvertidorXML().RespuestaGeneralSIG("500", "Error en el envío de datos, por favor, intente de nuevo");
//        }
//
//        XML = Utils.codificaCaracteres(XML);
//        return new EliminacionControler().EliminacionDeGuias(XML);
//    }
}
