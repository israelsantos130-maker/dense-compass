package com.example.bussoladensa;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class ModComponents {
	/**
	 * Alvo salvo em cada bússola. GlobalPos = dimensão + BlockPos (X, Y, Z),
	 * para a bússola não apontar para o lugar errado no Nether ou no End.
	 * "persistent" grava no mundo; "networkSynchronized" envia ao cliente para o HUD.
	 */
	public static final DataComponentType<GlobalPos> TARGET = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			Identifier.fromNamespaceAndPath(BussolaDensaMod.MOD_ID, "target"),
			DataComponentType.<GlobalPos>builder()
					.persistent(GlobalPos.CODEC)
					.networkSynchronized(GlobalPos.STREAM_CODEC)
					.build());

	/** Chamar este método força o carregamento da classe e, com isso, o registro. */
	public static void initialize() {
	}

	private ModComponents() {
	}
}
