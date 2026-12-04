namespace ClinicaVeterinaria.Application.Exceptions;

public sealed class NaoEncontradoException(string message) : Exception(message)
{
}
