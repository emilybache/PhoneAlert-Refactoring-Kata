
class TemplateProcessor {
    fun processTemplate(
        template: String,
        templateData: Map<String, String>,
    ): String {
        var processedTemplate = template
        templateData.forEach { (key, value) ->
            val placeholder = "\$$key"
            processedTemplate = processedTemplate.replace(placeholder, value)
        }
        return processedTemplate
    }
}
