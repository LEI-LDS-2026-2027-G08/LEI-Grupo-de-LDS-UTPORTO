namespace ClinicaVeterinaria.IntegrationTests.Infraestrutura;

/// <summary>
/// Base comum dos testes de integração.
/// Garante que cada teste começa com o mesmo estado conhecido da base de dados.
/// </summary>
public abstract class TesteIntegracaoBase(IntegracaoFixture fixture) : IAsyncLifetime
{
    protected IntegracaoFixture Fixture { get; } = fixture;

    public Task InitializeAsync()
    {
        return Fixture.ResetarBaseDadosAsync();
    }

    public Task DisposeAsync()
    {
        return Task.CompletedTask;
    }
}
