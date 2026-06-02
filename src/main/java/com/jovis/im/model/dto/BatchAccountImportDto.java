package com.jovis.im.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class BatchAccountImportDto {

    private List<AccountImportDto> accounts;
}
