# Run from jsp-classroom. The classpath lets javac find the Servlet API and Connector/J.
# A regular terminal uses the Tomcat JAR two folders up and the JARs under WEB-INF/lib.
# The wildcard includes each Java package. javac creates WEB-INF/classes as needed.
# The login URL prints after a successful compile.
CLASSPATH="${CLASSPATH:-../../lib/servlet-api.jar:WEB-INF/lib/*}" javac -d WEB-INF/classes "${JSP_CLASSROOM_SOURCE:-WEB-INF/src}"/classroom/*/*.java && echo http://localhost:8080/jsp-classroom/login
