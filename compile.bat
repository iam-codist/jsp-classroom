@rem Run from jsp-classroom in a VS Code Command Prompt.
@rem Workspace settings supply the source path and the Servlet API and Connector/J classpath.
@rem Compile all three classroom packages into WEB-INF\classes and print the login URL on success.
javac -d WEB-INF\classes "%JSP_CLASSROOM_SOURCE%"\classroom\auth\*.java "%JSP_CLASSROOM_SOURCE%"\classroom\db\*.java "%JSP_CLASSROOM_SOURCE%"\classroom\student\*.java && echo http://localhost:8080/jsp-classroom/login
