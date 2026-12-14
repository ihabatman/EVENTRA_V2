package my.edu.uniklmiit.eventra.committee;
public record DepartmentView(String publicId,String name){ static DepartmentView from(Department d){return new DepartmentView(d.getPublicId(),d.getName());}}
