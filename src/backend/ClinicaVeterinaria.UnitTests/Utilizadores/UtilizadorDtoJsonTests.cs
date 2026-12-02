using System.Text.Json;
using ClinicaVeterinaria.Api.DTOs.Utilizadores;
using Xunit;

namespace ClinicaVeterinaria.UnitTests.Utilizadores;

public class UtilizadorDtoJsonTests
{
    [Theory]
    [InlineData("{}", null)]
    [InlineData("{\"PodeRegistarApoio\":true}", true)]
    [InlineData("{\"PodeRegistarApoio\":false}", false)]
    public void AtualizacaoInterpretaAutorizacao(
        string json, bool? esperado)
    {
        var dto = JsonSerializer.Deserialize<UpdateUtilizadorDto>(json);

        Assert.NotNull(dto);
        Assert.Equal(esperado, dto.PodeRegistarApoio);
    }

    [Theory]
    [InlineData("{}", null)]
    [InlineData("{\"PodeRegistarApoio\":true}", true)]
    [InlineData("{\"PodeRegistarApoio\":false}", false)]
    public void CriacaoInterpretaAutorizacao(
        string json, bool? esperado)
    {
        var dto = JsonSerializer.Deserialize<CreateUtilizadorDto>(json);

        Assert.NotNull(dto);
        Assert.Equal(esperado, dto.PodeRegistarApoio);
    }
}
