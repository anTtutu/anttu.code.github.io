package ${outputPackage};

<#if comment??>
   /**
    * ${comment}
    * Author: ${author}
    * Created on: ${creationDate}
    */
</#if>
<#if useLombok>
import lombok.Data;

    @Data
    public class ${className} {
<#else>
    public class ${className} {
</#if>
<#list fields as field>
   /**
    *${field.comment}
    */
    <#if field.type == "Date" || field.type == "" || field.type == "">
    <#-->@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")</#-->
    @JSONField(format="yyyy-MM-dd HH:mm:ss")
    </#if>
    private ${field.type} ${field.name};
</#list>

<#if !useLombok>
// Getters and Setters
    <#list fields as field>
    public ${field.type} get${field.name?cap_first}() {
        return ${field.name};
    }

    public void set${field.name?cap_first}(${field.type} ${field.name}) {
        this.${field.name} = ${field.name};
    }
    </#list>
</#if>
}
