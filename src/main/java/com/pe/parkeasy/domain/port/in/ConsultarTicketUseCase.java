package com.pe.parkeasy.domain.port.in;

import com.pe.parkeasy.domain.model.TicketDetalle;

public interface ConsultarTicketUseCase {

    TicketDetalle consultar(String id);
}
