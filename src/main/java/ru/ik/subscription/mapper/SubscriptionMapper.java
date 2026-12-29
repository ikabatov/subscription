package ru.ik.subscription.mapper;

import org.mapstruct.Mapper;
import ru.ik.subscription.dto.SubscriptionResponse;
import ru.ik.subscription.entity.Subscription;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {

    SubscriptionResponse toDto(Subscription subscription);
}
