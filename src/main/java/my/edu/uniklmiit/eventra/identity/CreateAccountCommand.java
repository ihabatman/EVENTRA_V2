package my.edu.uniklmiit.eventra.identity;
public record CreateAccountCommand(String email,String displayName,String temporaryPassword,AccountRole role){}
