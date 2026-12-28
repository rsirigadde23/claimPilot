package com.claimpilot.policy;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PolicyMapper {
    @Mapping(target = "customerId", source = "customer.id")

    PolicyResponse toResponse(Policy policy);
    List<PolicyResponse> toResponses(List<Policy> policies);
}
