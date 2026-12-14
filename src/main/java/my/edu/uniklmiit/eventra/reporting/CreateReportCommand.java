package my.edu.uniklmiit.eventra.reporting;

import java.util.List;

public record CreateReportCommand(String title, String summary, String outcomes, String challenges,
                                  String recommendations, List<String> taskIds) {}
