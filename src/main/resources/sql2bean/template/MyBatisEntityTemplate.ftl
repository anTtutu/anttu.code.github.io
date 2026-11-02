package ${outputPackage};

import java.io.Serializable;
<#if useLombok>
import lombok.Data;

    @Data
    public class ${className} implements Serializable {

    private static final long serialVersionUID = 1L;
<#else>
    public class ${className} implements Serializable {

    private static final long serialVersionUID = 1L;
</#if>
<#if comment??>
   /**
    * ${comment}
    * Author: ${author}
    * Created on: ${creationDate}
    */
</#if>
<#list fields as field>
    // ${field.comment}
    private ${field.type} ${field.name};
</#list>

// Getters and Setters
<#list fields as field>
    public ${field.type} get${field.name?cap_first}() {
        return ${field.name};
    }

    public void set${field.name?cap_first}(${field.type} ${field.name}) {
        this.${field.name} = ${field.name};
    }
</#list>
}