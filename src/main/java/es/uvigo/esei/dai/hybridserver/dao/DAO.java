package es.uvigo.esei.dai.hybridserver.dao;

import java.util.List;

public interface DAO {
    public void create(String contenido); // Debe asignárse el id generado

  public void update(String employee) throws PageNotFoundException;

  public void delete(int id) throws PageNotFoundException;

  public String get(int id) throws PageNotFoundException;

  public List<String> list();

}
