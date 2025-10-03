package es.uvigo.esei.dai.hybridserver.controller;

import es.uvigo.esei.dai.hybridserver.dao.HTMLDAO;

public class HTMLController extends ResourceController {

    public HTMLController(HTMLDAO dao) {
        super.dao = dao;
    }
}
