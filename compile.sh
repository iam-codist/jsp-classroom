CLASSPATH="${CLASSPATH:-../../lib/servlet-api.jar}" javac -d WEB-INF/classes "${JSP_CLASSROOM_SOURCE:-WEB-INF/src}"/classroom/*/*.java && echo http://localhost:8080/jsp-classroom/login
