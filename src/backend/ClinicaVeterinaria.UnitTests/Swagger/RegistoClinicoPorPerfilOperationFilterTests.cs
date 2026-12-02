using System;
using System.Text.Json;
using ClinicaVeterinaria.Api.Controllers;
using ClinicaVeterinaria.Api.DTOs.RegistosClinicos;
using ClinicaVeterinaria.Api.Swagger;
using Microsoft.AspNetCore.Mvc.ApiExplorer;
using Microsoft.OpenApi.Models;
using Swashbuckle.AspNetCore.SwaggerGen;
using Xunit;

namespace ClinicaVeterinaria.UnitTests.Swagger;

public class RegistoClinicoPorPerfilOperationFilterTests
{
    [Theory]
    [InlineData(
        nameof(RegistosClinicosController.Obter),
        typeof(RegistoClinicoDto),
        typeof(RegistoClinicoAuxiliarDto))]
    [InlineData(
        nameof(RegistosClinicosController.ObterHistorico),
        typeof(HistoricoClinicoDto),
        typeof(HistoricoClinicoAuxiliarDto))]
    public void DocumentaRespostasPorPerfil(
        string metodo, Type completo, Type reduzido)
    {
        var gerador = new SchemaGenerator(
            new SchemaGeneratorOptions(),
            new JsonSerializerDataContractResolver(
                new JsonSerializerOptions()));

        var contexto = new OperationFilterContext(
            new ApiDescription(),
            gerador,
            new SchemaRepository(),
            typeof(RegistosClinicosController).GetMethod(metodo)!);

        var operacao = new OpenApiOperation
        {
            Responses = new OpenApiResponses
            {
                ["200"] = new OpenApiResponse
                {
                    Content =
                    {
                        ["application/json"] = new OpenApiMediaType()
                    }
                }
            }
        };

        new RegistoClinicoPorPerfilOperationFilter()
            .Apply(operacao, contexto);

        var schemas = operacao.Responses["200"]
            .Content["application/json"].Schema.AnyOf;

        Assert.Equal(2, schemas.Count);
        Assert.Equal(completo.Name, schemas[0].Reference.Id);
        Assert.Equal(reduzido.Name, schemas[1].Reference.Id);

        Assert.Contains(
            "sem notas clínicas nem diagnóstico",
            operacao.Responses["200"].Description);
    }
}
