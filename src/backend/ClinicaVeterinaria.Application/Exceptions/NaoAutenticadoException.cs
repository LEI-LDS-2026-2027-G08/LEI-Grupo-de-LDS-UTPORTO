namespace ClinicaVeterinaria.Application.Exceptions;

public sealed class NaoAutenticadoException(string message) : Exception(message)
{
}
