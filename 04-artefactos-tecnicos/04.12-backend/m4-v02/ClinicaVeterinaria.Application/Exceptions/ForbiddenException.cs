using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace ClinicaVeterinaria.Application.Exceptions;

public sealed class ForbiddenException(string message) : Exception(message)
{
}
